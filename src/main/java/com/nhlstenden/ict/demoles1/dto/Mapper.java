package com.nhlstenden.ict.demoles1.dto;

public interface Mapper<TEntity, TDto> {
    TEntity toEntity(TDto dto);
    TDto toDto(TEntity entity);
}
