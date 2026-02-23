package com.gustavo.chiclla.customerposition.mapper;

import com.gustavo.chiclla.customerposition.api.model.PersonPositionResponse;
import com.gustavo.chiclla.customerposition.model.entity.CustomerPosition;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper: CustomerPosition entity → PersonPositionResponse (generated DTO).
 *
 * Java 21 note: switch expression used in enum conversion for exhaustive, readable mapping.
 * tiuxDetail is ignored here — injected by TiuxGeneratorService after mapping.
 */
@Mapper(componentModel = "spring")
public interface CustomerPositionMapper {

//    @Mapping(target = "relationType",  source = "relationType",  qualifiedByName = "toRelationTypeEnum")
//    @Mapping(target = "retrievedAt",   expression = "java(java.time.LocalDateTime.now())")
//    @Mapping(target = "tiuxDetail",    ignore = true)
    PersonPositionResponse toResponse(CustomerPosition entity);

    /**
     * Java 21: switch expression with exhaustive pattern matching for enum conversion.
     * Returns null for unknown values instead of throwing — safe for external data.
     */
/*
    @Named("toRelationTypeEnum")
    default PersonPositionResponse.RelationTypeEnum toRelationTypeEnum(String value) {
        if (value == null) return null;
        return switch (value) {
            case "TITULAR"             -> PersonPositionResponse.RelationTypeEnum.TITULAR;
            case "RELACIONADO"         -> PersonPositionResponse.RelationTypeEnum.RELACIONADO;
            case "REPRESENTANTE_LEGAL" -> PersonPositionResponse.RelationTypeEnum.REPRESENTANTE_LEGAL;
            default                    -> null;
        };
    }
*/
}
