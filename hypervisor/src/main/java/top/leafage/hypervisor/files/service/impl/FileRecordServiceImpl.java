/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package top.leafage.hypervisor.files.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import top.leafage.common.logging.annotation.OperationLog;
import top.leafage.hypervisor.files.domain.FileRecord;
import top.leafage.hypervisor.files.domain.vo.FileRecordVO;
import top.leafage.hypervisor.files.domain.vo.FileStatisticsVO;
import top.leafage.hypervisor.files.repository.FileRecordRepository;
import top.leafage.hypervisor.files.service.FileRecordService;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;

/**
 * file service impl.
 *
 * @author wq li
 */
@OperationLog("files")
@Service
public class FileRecordServiceImpl implements FileRecordService {

    private static final String IMAGE = "Image";
    private static final String VIDEO = "Video";
    private static final String DOCUMENT = "Document";
    private static final String OTHER = "Other";
    private static final List<String> CATEGORY = List.of(IMAGE, VIDEO, DOCUMENT, OTHER);

    private final FileRecordRepository fileRecordRepository;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    @Value("${leafage.files.upload-dir:uploads}")
    private String uploadDir = "uploads";

    public FileRecordServiceImpl(FileRecordRepository fileRecordRepository, JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.fileRecordRepository = fileRecordRepository;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
    }

    @Override
    public Page<FileRecordVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Criteria criteria = buildCriteria(filters, FileRecord.class);
        if (!StringUtils.hasText(filters) || !filters.contains("superiorId")) {
            criteria = criteria.and("superiorId").isNull();
        }

        List<FileRecordVO> voList = jdbcAggregateTemplate.findAll(query(criteria).with(pageable), FileRecord.class)
                .stream().map(FileRecordVO::from)
                .toList();
        return new PageImpl<>(voList, pageable, jdbcAggregateTemplate.count(query(criteria), FileRecord.class));
    }

    @Override
    public FileRecordVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return fileRecordRepository.findById(id)
                .map(FileRecordVO::from)
                .orElseThrow(() -> new NoSuchElementException("file record not found: " + id));
    }

    @Transactional
    @Override
    public FileRecordVO upload(MultipartFile file, Long superiorId) {
        String originalFilename = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename() : file.getName();
        FileRecord record = new FileRecord();
        record.setSuperiorId(superiorId == null ? null : AggregateReference.to(superiorId));
        record.setName(originalFilename);
        String extension = null;
        if (originalFilename != null) {
            int lastDot = originalFilename.lastIndexOf('.');
            if (lastDot > 0) {
                extension = originalFilename.substring(lastDot + 1);
                record.setExtension(extension);
            }
        }

        Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        String storedName = UUID.randomUUID() + (StringUtils.hasText(extension) ? "." + extension : "");
        Path target = baseDir.resolve(storedName).normalize();
        try {
            Files.createDirectories(baseDir);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file: " + originalFilename, e);
        }

        record.setPath(target.toString());
        record.setContentType(Objects.requireNonNullElse(file.getContentType(), MediaType.APPLICATION_OCTET_STREAM_VALUE));
        record.setSize(file.getSize());
        record.setDirectory(false);
        FileRecord entity = fileRecordRepository.save(record);
        return FileRecordVO.from(entity);
    }

    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!fileRecordRepository.existsById(id)) {
            throw new NoSuchElementException("file record not found: " + id);
        }
        fileRecordRepository.deleteById(id);
    }

    @Override
    public List<FileStatisticsVO> statistics() {
        List<FileRecord> fileRecords = fileRecordRepository.findAllBy();
        if (CollectionUtils.isEmpty(fileRecords)) {
            return Collections.emptyList();
        }

        Map<String, FileStatisticsVO> result = new HashMap<>();
        for (FileRecord file : fileRecords) {
            if (file.isDirectory()) {
                continue;
            }

            String category = category(file);
            result.compute(
                    category,
                    (key, value) -> value == null
                            ? new FileStatisticsVO(key, 1, file.getSize())
                            : new FileStatisticsVO(
                            key,
                            value.count() + 1,
                            value.size() + file.getSize()
                    )
            );
        }
        return CATEGORY.stream().map(category -> result.getOrDefault(
                        category,
                        new FileStatisticsVO(category, 0, 0)
                ))
                .toList();
    }


    private String category(FileRecord fileRecord) {
        String mime = fileRecord.getContentType();

        if (mime != null) {
            if (mime.startsWith("image/")) {
                return "Image";
            }
            if (mime.startsWith("video/")) {
                return "Video";
            }
            if (mime.startsWith("text/")
                    || mime.equals("application/pdf")
                    || mime.contains("word")
                    || mime.contains("excel")) {
                return "Document";
            }
        }

        return "Other";
    }

}
