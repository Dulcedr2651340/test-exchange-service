package pe.test.exchange.infrastructure.persistence;

import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import pe.test.exchange.domain.model.Exchange;
import pe.test.exchange.domain.repository.ExchangeRepository;

@Repository
@RequiredArgsConstructor
public class ExchangeRepositoryImpl implements ExchangeRepository{
    private final ExchangeJpaRepository jpaRepository;
    private final ExchangePersistenceMapper mapper;

    @Override
    public Exchange save(Exchange exchange) {
           ExchangeEntity entity = mapper.toEntity(exchange);

        ExchangeEntity savedEntity = jpaRepository.save(entity);

        return mapper.toDomain(savedEntity);
    }
    
    
}
