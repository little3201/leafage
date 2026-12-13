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
 */

package top.leafage.hypervisor.files.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import top.leafage.hypervisor.files.domain.dto.FileRecordDTO;
import top.leafage.hypervisor.files.domain.vo.FileRecordVO;
import top.leafage.hypervisor.files.domain.vo.FileStatisticsVO;
import top.leafage.hypervisor.files.service.FileRecordService;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * File controller.
 *
 * @author wq li
 */
@RestController
@RequestMapping("/files")
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);

    private final FileRecordService fileRecordService;

    /**
     * Constructor for FileController.
     *
     * @param fileRecordService a {@link FileRecordService} object
     */
    public FileController(FileRecordService fileRecordService) {
        this.fileRecordService = fileRecordService;
    }

    /**
     * 分页查询
     *
     * @param page       页码
     * @param size       分页数据大小，最大 500
     * @param sortBy     排序字段，若为 null，默认为主键 id
     * @param descending 排序方向，若为 false, 即正序排列
     * @param filters    过滤条件，格式：field:condition:value，如：name:like:test
     * @return 查询的数据集，异常时返回204状态码
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files')")
    @GetMapping
    public ResponseEntity<Page<FileRecordVO>> retrieve(@RequestParam int page, @RequestParam int size,
                                                       String sortBy, boolean descending, String filters) {
        Page<FileRecordVO> voPage = fileRecordService.retrieve(page, size, sortBy, descending, filters);
        return ResponseEntity.ok(voPage);
    }

    /**
     * Fetch.
     *
     * @param id The pk.
     * @return the result.
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files')")
    @GetMapping("/{id}")
    public ResponseEntity<FileRecordVO> fetch(@PathVariable Long id) {
        FileRecordVO vo = fileRecordService.fetch(id);
        return ResponseEntity.ok(vo);
    }

    /**
     * Statistics.
     *
     * @return the result.
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files')")
    @GetMapping("/statistics")
    public ResponseEntity<List<FileStatisticsVO>> statistics() {
        List<FileStatisticsVO> voList = fileRecordService.statistics();
        return ResponseEntity.ok(voList);
    }

    /**
     * create.
     *
     * @param dto the request body.
     * @return the result.
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files:create')")
    @PostMapping
    public ResponseEntity<FileRecordVO> create(@Valid @RequestBody FileRecordDTO dto) {
        FileRecordVO vo = fileRecordService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(vo);
    }

    /**
     * upload.
     *
     * @param file the request body.
     * @return the result.
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files:upload')")
    @PostMapping("/upload")
    public ResponseEntity<FileRecordVO> upload(MultipartFile file, Long superiorId) {
        FileRecordVO vo = fileRecordService.upload(file, superiorId);
        return ResponseEntity.ok(vo);
    }

    /**
     * Fetch.
     *
     * @param id The pk.
     * @return the result.
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files:download')")
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, HttpServletResponse response) throws IOException {
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        FileRecordVO vo = fileRecordService.fetch(id);
        Resource resource = new FileSystemResource(vo.path());

        if (!resource.exists() || !resource.isReadable()) {
            logger.warn("resource not exists or not readable: path={}", vo.path());
            return ResponseEntity.notFound().build();
        }

        String fileName = vo.name();
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"; " +
                        "filename*=UTF-8''" + encodedFileName)
                .contentLength(resource.contentLength())
                .body(resource);
    }

    /**
     * Enable.
     *
     * @param id The pk.
     * @return the result.
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files:enable')")
    @PatchMapping("/{id}/enable")
    public ResponseEntity<Boolean> enable(@PathVariable Long id) {
        boolean enabled = fileRecordService.enable(id);
        return ResponseEntity.ok(enabled);
    }

    /**
     * Disable.
     *
     * @param id The pk.
     * @return the result.
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files:disable')")
    @PatchMapping("/{id}/disable")
    public ResponseEntity<Boolean> disable(@PathVariable Long id) {
        boolean disable = fileRecordService.disable(id);
        return ResponseEntity.ok(disable);
    }

    /**
     * Remove.
     *
     * @param id The pk.
     * @return 如果删除成功，返回200状态码，否则返回417状态码
     */
    @PreAuthorize("hasRole('USER') || hasAuthority('files:remove')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        fileRecordService.remove(id);
        return ResponseEntity.noContent().build();
    }
}
