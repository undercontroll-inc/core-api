package com.undercontroll.application.dto.stockimport;

public record NewComponentCommand(
        String name,
        String brand,
        String category,
        String description
) {
    public static NewComponentCommand fromDomain(com.undercontroll.domain.model.stockimport.NewComponentSpec source) {
        if (source == null) return null;
        return new NewComponentCommand(
                source.name(),
                source.brand(),
                source.category(),
                source.description());
    }
    public com.undercontroll.domain.model.stockimport.NewComponentSpec toDomain() {
        return new com.undercontroll.domain.model.stockimport.NewComponentSpec(
                name,
                brand,
                category,
                description);
    }
}
