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

package top.leafage.hypervisor.audits.service.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.hypervisor.audits.domain.AuditLog;
import top.leafage.hypervisor.audits.domain.vo.AuditLogVO;
import top.leafage.hypervisor.audits.repository.AuditLogRepository;
import top.leafage.hypervisor.audits.service.AuditLogService;

import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;

/**
 * audit log service impl.
 *
 * @author wq li
 */
@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Constructor for AuditLogServiceImpl.
     *
     * @param auditLogRepository a {@link AuditLogRepository} object
     */
    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<AuditLogVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);

        Specification<AuditLog> spec = (root, _, cb) ->
                buildPredicate(filters, cb, root).orElse(null);

        return auditLogRepository.findAll(spec, pageable)
                .map(AuditLogVO::from);
    }

    @Override
    public AuditLogVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return auditLogRepository.findById(id)
                .map(AuditLogVO::from)
                .orElseThrow(() -> new EntityNotFoundException("audit log not found: " + id));
    }

    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!auditLogRepository.existsById(id)) {
            throw new EntityNotFoundException("audit log not found: " + id);
        }
        auditLogRepository.deleteById(id);
    }

}
