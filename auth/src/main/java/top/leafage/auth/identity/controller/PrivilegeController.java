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
package top.leafage.auth.identity.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import top.leafage.auth.identity.domain.dto.PrivilegeDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeVO;
import top.leafage.auth.identity.service.PrivilegeService;
import top.leafage.common.data.core.domain.TreeNode;
import top.leafage.common.poi.excel.ExcelReader;

import java.io.IOException;
import java.security.Principal;
import java.util.List;


/**
 * privilege controller.
 *
 * @author wq li
 */
@RestController
@RequestMapping("/privileges")
public class PrivilegeController {

    private final PrivilegeService privilegeService;

    /**
     * Constructor for PrivilegeController.
     *
     * @param privilegeService a {@link PrivilegeService} object
     */
    public PrivilegeController(PrivilegeService privilegeService) {
        this.privilegeService = privilegeService;
    }


    /**
     * Retrieves a paginated list of records.
     *
     * @param page       The page number.
     * @param size       The number of records per page.
     * @param sortBy     The field to sort by.
     * @param descending Whether sorting should be in descending order.
     * @param filters    The filters.
     * @return A paginated list of records, or 204 status code if an error occurs.
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('privileges')")
    @GetMapping
    public ResponseEntity<Page<PrivilegeVO>> retrieve(@RequestParam int page, @RequestParam int size,
                                                      String sortBy, boolean descending, String filters) {
        Page<PrivilegeVO> voPage = privilegeService.retrieve(page, size, sortBy, descending, filters);
        return ResponseEntity.ok(voPage);
    }

    /**
     * 查询树形数据
     *
     * @return the result.
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/tree")
    public ResponseEntity<List<TreeNode<Long>>> tree(Principal principal) {
        List<TreeNode<Long>> treeNodes = privilegeService.tree(principal.getName());
        return ResponseEntity.ok(treeNodes);
    }

    /**
     * fetch by id.
     *
     * @param superiorId the pk.
     * @return 查询到的信息，否则返回204状态码
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('privileges')")
    @GetMapping("/{superiorId}/subset")
    public ResponseEntity<List<PrivilegeVO>> subset(@PathVariable Long superiorId) {
        List<PrivilegeVO> voList = privilegeService.subset(superiorId);
        return ResponseEntity.ok(voList);
    }

    /**
     * fetch by id.
     *
     * @param id the pk.
     * @return 查询到的信息，否则返回204状态码
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('privileges')")
    @GetMapping("/{id}")
    public ResponseEntity<PrivilegeVO> fetch(@PathVariable Long id) {
        PrivilegeVO vo = privilegeService.fetch(id);
        return ResponseEntity.ok(vo);
    }

    /**
     * modify.
     *
     * @param id  the pk.
     * @param dto the request body.
     * @return 编辑后的信息，否则返回417状态码
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('privileges:modify')")
    @PutMapping("/{id}")
    public ResponseEntity<PrivilegeVO> modify(@PathVariable Long id, @Valid @RequestBody PrivilegeDTO dto) {
        PrivilegeVO vo = privilegeService.modify(id, dto);
        return ResponseEntity.accepted().body(vo);
    }

    /**
     * enable.
     *
     * @param id the pk.
     * @return 编辑后的信息，否则返回417状态码
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('privileges:enable')")
    @PatchMapping("/{id}/enable")
    public ResponseEntity<Boolean> enable(@PathVariable Long id) {
        boolean enabled = privilegeService.enable(id);
        return ResponseEntity.ok(enabled);
    }

    /**
     * disable.
     *
     * @param id the pk.
     * @return the result.
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('privileges:disable')")
    @PatchMapping("/{id}/disable")
    public ResponseEntity<Boolean> disable(@PathVariable Long id) {
        boolean disabled = privilegeService.disable(id);
        return ResponseEntity.ok(disabled);
    }

    /**
     * import..
     *
     * @return the result.
     */
    @PreAuthorize("hasAuthority('privileges:import')")
    @PostMapping("/import")
    public ResponseEntity<List<PrivilegeVO>> importFromFile(MultipartFile file) throws IOException {
        List<PrivilegeDTO> dtoList = ExcelReader.read(file.getInputStream(), PrivilegeDTO.class);
        List<PrivilegeVO> voList = privilegeService.createAll(dtoList);

        return ResponseEntity.ok().body(voList);
    }

}
