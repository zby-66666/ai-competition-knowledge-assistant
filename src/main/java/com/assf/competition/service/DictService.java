package com.assf.competition.service;

import com.assf.competition.domain.dto.DictItemDTO;
import com.assf.competition.domain.dto.DictTypeDTO;
import com.assf.competition.domain.entity.SysDictItem;
import com.assf.competition.domain.entity.SysDictType;
import com.assf.competition.domain.vo.DictItemVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.SysDictItemMapper;
import com.assf.competition.mapper.SysDictTypeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DictService {

    private final SysDictTypeMapper typeMapper;
    private final SysDictItemMapper itemMapper;
    private final AuditLogService auditLogService;

    // ========== 公共接口 ==========

    /**
     * 获取字典项列表（公共，给下拉用）
     */
    public List<DictItemVO> getItemsByTypeCode(String typeCode) {
        SysDictType type = typeMapper.selectOne(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTypeCode, typeCode)
                .last("limit 1"));
        if (type == null || !Boolean.TRUE.equals(type.getEnabled())) {
            return List.of();
        }
        List<SysDictItem> items = itemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getTypeCode, typeCode)
                .eq(SysDictItem::getEnabled, true)
                .orderByAsc(SysDictItem::getSort));
        return items.stream().map(this::toItemVO).collect(Collectors.toList());
    }

    // ========== 字典类型管理 ==========

    public Page<SysDictType> getTypePage(int page, int size, String keyword) {
        Page<SysDictType> p = new Page<>(page, size);
        LambdaQueryWrapper<SysDictType> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(SysDictType::getTypeCode, keyword)
                    .or().like(SysDictType::getTypeName, keyword));
        }
        wrapper.orderByDesc(SysDictType::getCreatedAt);
        return typeMapper.selectPage(p, wrapper);
    }

    @Transactional
    public void createType(DictTypeDTO dto) {
        // 检查编码唯一
        Long count = typeMapper.selectCount(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTypeCode, dto.getTypeCode()));
        if (count > 0) {
            throw new BusinessException("类型编码已存在");
        }
        SysDictType entity = new SysDictType();
        BeanUtils.copyProperties(dto, entity);
        entity.setCreatedAt(LocalDateTime.now());
        typeMapper.insert(entity);
        auditLogService.log("DICT", "CREATE_TYPE", "SysDictType", entity.getId(), Map.of("typeCode", entity.getTypeCode()));
    }

    @Transactional
    public void updateType(Long id, DictTypeDTO dto) {
        SysDictType entity = typeMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("字典类型不存在");
        }
        // 如果修改了编码，检查唯一性
        if (!entity.getTypeCode().equals(dto.getTypeCode())) {
            Long count = typeMapper.selectCount(new LambdaQueryWrapper<SysDictType>()
                    .eq(SysDictType::getTypeCode, dto.getTypeCode()));
            if (count > 0) {
                throw new BusinessException("类型编码已存在");
            }
            // 同步更新字典项的 typeCode
            itemMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SysDictItem>()
                    .eq(SysDictItem::getTypeCode, entity.getTypeCode())
                    .set(SysDictItem::getTypeCode, dto.getTypeCode()));
        }
        entity.setTypeCode(dto.getTypeCode());
        entity.setTypeName(dto.getTypeName());
        entity.setEnabled(dto.getEnabled());
        entity.setUpdatedAt(LocalDateTime.now());
        typeMapper.updateById(entity);
        auditLogService.log("DICT", "UPDATE_TYPE", "SysDictType", entity.getId(), Map.of("typeCode", entity.getTypeCode()));
    }

    @Transactional
    public void enableType(Long id, boolean enabled) {
        SysDictType entity = typeMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("字典类型不存在");
        }
        entity.setEnabled(enabled);
        entity.setUpdatedAt(LocalDateTime.now());
        typeMapper.updateById(entity);
        auditLogService.log("DICT", enabled ? "ENABLE_TYPE" : "DISABLE_TYPE", "SysDictType", entity.getId(),
                Map.of("typeCode", entity.getTypeCode(), "enabled", enabled));
    }

    @Transactional
    public void deleteType(Long id) {
        SysDictType entity = typeMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("字典类型不存在");
        }
        // 删除关联的字典项
        itemMapper.delete(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getTypeCode, entity.getTypeCode()));
        typeMapper.deleteById(id);
        auditLogService.log("DICT", "DELETE_TYPE", "SysDictType", id, Map.of("typeCode", entity.getTypeCode()));
    }

    // ========== 字典项管理 ==========

    public Page<SysDictItem> getItemPage(int page, int size, String typeCode) {
        Page<SysDictItem> p = new Page<>(page, size);
        LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<>();
        if (typeCode != null && !typeCode.isEmpty()) {
            wrapper.eq(SysDictItem::getTypeCode, typeCode);
        }
        wrapper.orderByAsc(SysDictItem::getSort).orderByDesc(SysDictItem::getCreatedAt);
        return itemMapper.selectPage(p, wrapper);
    }

    @Transactional
    public void createItem(DictItemDTO dto) {
        // 检查类型是否存在
        Long typeCount = typeMapper.selectCount(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTypeCode, dto.getTypeCode()));
        if (typeCount == 0) {
            throw new BusinessException("字典类型不存在");
        }
        // 检查项编码唯一
        Long count = itemMapper.selectCount(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getTypeCode, dto.getTypeCode())
                .eq(SysDictItem::getItemCode, dto.getItemCode()));
        if (count > 0) {
            throw new BusinessException("该类型下项编码已存在");
        }
        SysDictItem entity = new SysDictItem();
        BeanUtils.copyProperties(dto, entity);
        entity.setCreatedAt(LocalDateTime.now());
        itemMapper.insert(entity);
        Map<String, Object> detail = new HashMap<>();
        detail.put("typeCode", entity.getTypeCode());
        detail.put("itemCode", entity.getItemCode());
        auditLogService.log("DICT", "CREATE_ITEM", "SysDictItem", entity.getId(), detail);
    }

    @Transactional
    public void updateItem(Long id, DictItemDTO dto) {
        SysDictItem entity = itemMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("字典项不存在");
        }
        // 如果修改了编码，检查唯一性
        if (!entity.getItemCode().equals(dto.getItemCode()) || !entity.getTypeCode().equals(dto.getTypeCode())) {
            Long count = itemMapper.selectCount(new LambdaQueryWrapper<SysDictItem>()
                    .eq(SysDictItem::getTypeCode, dto.getTypeCode())
                    .eq(SysDictItem::getItemCode, dto.getItemCode())
                    .ne(SysDictItem::getId, id));
            if (count > 0) {
                throw new BusinessException("该类型下项编码已存在");
            }
        }
        entity.setTypeCode(dto.getTypeCode());
        entity.setItemCode(dto.getItemCode());
        entity.setItemName(dto.getItemName());
        entity.setSort(dto.getSort());
        entity.setEnabled(dto.getEnabled());
        entity.setUpdatedAt(LocalDateTime.now());
        itemMapper.updateById(entity);
        Map<String, Object> detail = new HashMap<>();
        detail.put("typeCode", entity.getTypeCode());
        detail.put("itemCode", entity.getItemCode());
        auditLogService.log("DICT", "UPDATE_ITEM", "SysDictItem", entity.getId(), detail);
    }

    @Transactional
    public void enableItem(Long id, boolean enabled) {
        SysDictItem entity = itemMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("字典项不存在");
        }
        entity.setEnabled(enabled);
        entity.setUpdatedAt(LocalDateTime.now());
        itemMapper.updateById(entity);
        auditLogService.log("DICT", enabled ? "ENABLE_ITEM" : "DISABLE_ITEM", "SysDictItem", entity.getId(),
                Map.of("typeCode", entity.getTypeCode(), "itemCode", entity.getItemCode(), "enabled", enabled));
    }

    @Transactional
    public void deleteItem(Long id) {
        SysDictItem entity = itemMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("字典项不存在");
        }
        itemMapper.deleteById(id);
        auditLogService.log("DICT", "DELETE_ITEM", "SysDictItem", id,
                Map.of("typeCode", entity.getTypeCode(), "itemCode", entity.getItemCode()));
    }

    private DictItemVO toItemVO(SysDictItem item) {
        DictItemVO vo = new DictItemVO();
        BeanUtils.copyProperties(item, vo);
        return vo;
    }
}
