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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import top.leafage.common.poi.excel.ExcelReader;
import top.leafage.auth.identity.domain.dto.PrivilegeActionsDTO;
import top.leafage.auth.identity.domain.dto.RoleDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeActionsVO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.service.RoleService;

import java.io.IOException;
import java.util.List;

/**
 * Role controller.
 *
 * @author wq li
 */
@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    /**
     * Constructor for RoleController.
     *
     * @param roleService a {@link RoleService} object
     */
    public RoleController(RoleService roleService) {
        this.roleService = roleService;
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
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles')")
    @GetMapping
    public ResponseEntity<Page<RoleVO>> retrieve(@RequestParam int page, @RequestParam int size,
                                                 String sortBy, boolean descending, String filters) {
        Page<RoleVO> voPage = roleService.retrieve(page, size, sortBy, descending, filters);
        return ResponseEntity.ok(voPage);
    }

    /**
     * fetch by id.
     *
     * @param id The pk.
     * @return 如果查询到数据，返回查询到的信息，否则返回204状态码
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles')")
    @GetMapping("/{id}")
    public ResponseEntity<RoleVO> fetch(@PathVariable Long id) {
        RoleVO vo = roleService.fetch(id);
        return ResponseEntity.ok(vo);
    }

    /**
     * create.
     *
     * @param dto the request body.
     * @return the result.
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles:create')")
    @PostMapping
    public ResponseEntity<RoleVO> create(@Valid @RequestBody RoleDTO dto) {
        RoleVO vo = roleService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(vo);
    }

    /**
     * modify.
     *
     * @param id  The pk.
     * @param dto the request body.
     * @return the result.
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles:modify')")
    @PutMapping("/{id}")
    public ResponseEntity<RoleVO> modify(@PathVariable Long id, @Valid @RequestBody RoleDTO dto) {
        RoleVO vo = roleService.modify(id, dto);
        return ResponseEntity.accepted().body(vo);
    }

    /**
     * Remove.
     *
     * @param id The pk.
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles:remove')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        roleService.remove(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Enable.
     *
     * @param id The pk.
     * @return the result.
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles:enable')")
    @PatchMapping("/{id}/enable")
    public ResponseEntity<Boolean> enable(@PathVariable Long id) {
        boolean enabled = roleService.enable(id);
        return ResponseEntity.ok(enabled);
    }

    /**
     * Disable.
     *
     * @param id The pk.
     * @return 编辑后的信息，否则返回417状态码
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles:disable')")
    @PatchMapping("/{id}/disable")
    public ResponseEntity<Boolean> disable(@PathVariable Long id) {
        boolean disable = roleService.disable(id);
        return ResponseEntity.ok(disable);
    }

    /**
     * import.
     *
     * @return the result.
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles:import')")
    @PostMapping("/import")
    public ResponseEntity<List<RoleVO>> importFromFile(MultipartFile file) throws IOException {
        List<RoleDTO> dtoList = ExcelReader.read(file.getInputStream(), RoleDTO.class);
        List<RoleVO> voList = roleService.createAll(dtoList);

        return ResponseEntity.ok().body(voList);
    }

    /**
     * 保存role-privilege关联
     *
     * @param id   role id
     * @param dtos privilege actions dto
     * @return 操作结果
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles:authorize')")
    @PatchMapping("/{id}/privileges")
    public ResponseEntity<Void> authorize(@PathVariable Long id, @RequestBody List<PrivilegeActionsDTO> dtos) {
        roleService.authorize(id, dtos);
        return ResponseEntity.ok().build();
    }

    /**
     * 查询role-privilege关联
     *
     * @param id role代码
     * @return 操作结果
     */
    @PreAuthorize("hasRole('ADMIN') || hasAuthority('roles:authorize')")
    @GetMapping("/{id}/privileges")
    public ResponseEntity<List<PrivilegeActionsVO>> privileges(@PathVariable Long id) {
        List<PrivilegeActionsVO> privileges = roleService.privileges(id);
        return ResponseEntity.ok(privileges);
    }

}