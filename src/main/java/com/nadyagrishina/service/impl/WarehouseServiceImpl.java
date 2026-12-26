package com.nadyagrishina.service.impl;

import com.nadyagrishina.service.WarehouseService;

import com.nadyagrishina.dto.MovementDto;
import com.nadyagrishina.dto.MovementRequest;
import com.nadyagrishina.dto.WarehouseDto;
import com.nadyagrishina.entity.Movement;
import com.nadyagrishina.entity.Warehouse;
import com.nadyagrishina.repository.MovementRepository;
import com.nadyagrishina.repository.ProductRepository;
import com.nadyagrishina.repository.WarehouseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class WarehouseServiceImpl implements WarehouseService {
    private final WarehouseRepository warehouses;
    private final MovementRepository movements;
    private final ProductRepository products;

    public WarehouseServiceImpl(WarehouseRepository warehouses, MovementRepository movements,
                            ProductRepository products) {
        this.warehouses = warehouses;
        this.movements = movements;
        this.products = products;
    }

    @Override
    public List<WarehouseDto> warehouses() {
        return warehouses.findAllByOrderByNameAsc().stream()
                .map(w -> new WarehouseDto(w.getId(), w.getName(), w.getDescription())).toList();
    }

    @Override
    public List<MovementDto> history() {
        return movements.history();
    }

    @Override
    @Transactional
    public void save(WarehouseDto w) {
        if (w.name() == null || w.name().isBlank() || w.name().strip().length() > 120) {
            throw new IllegalArgumentException("Zadejte název skladu do 120 znaků.");
        }

        var warehouse = w.id() == null ? new Warehouse() : warehouses.findById(w.id())
                .orElseThrow(() -> new IllegalArgumentException("Sklad neexistuje."));
        warehouse.setName(w.name().strip());
        warehouse.setDescription(Objects.requireNonNullElse(w.description(), "").strip());
        warehouses.saveAndFlush(warehouse);
    }

    @Override
    @Transactional
    public void record(MovementRequest request) {
        if (request.kind() == null || request.reason() == null || request.reason().isBlank()) {
            throw new IllegalArgumentException("Vyberte typ pohybu a uveďte důvod.");
        }

        long source = request.warehouseId();
        Long destination = request.destinationId();
        boolean transfer = request.kind() == MovementRequest.Kind.TRANSFER;
        if (!warehouses.existsById(source) || (transfer && (destination == null || destination == source
                || !warehouses.existsById(destination))) || (!transfer && destination != null)) {
            throw new IllegalArgumentException("Zkontrolujte sklad. Pro přesun zvolte dva různé sklady.");
        }

        Integer count = request.quantity();
        boolean inventory = request.kind() == MovementRequest.Kind.ADJUSTMENT;
        if (count == null || count < 0 || (!inventory && count == 0)) {
            throw new IllegalArgumentException("Neplatný počet kusů.");
        }

        long product = request.productId();
        // Zámek před načtením zásoby zabrání souběžnému výdeji stejných kusů.
        if (products.lockById(product).isEmpty()) {
            throw new IllegalArgumentException("Produkt neexistuje.");
        }

        long available = movements.quantity(product, source);
        if (transfer && available < count) {
            throw new IllegalArgumentException("Na zdrojovém skladu je jen " + available + " ks.");
        }

        long delta = inventory ? count - available : transfer ? -count : count;
        if (delta == 0 || delta < Integer.MIN_VALUE) {
            throw new IllegalArgumentException("Stav se nezměnil nebo je rozdíl příliš velký.");
        }

        UUID reference = transfer ? UUID.randomUUID() : null;
        String reason = request.reason().strip();
        append(product, source, request.kind().name(), (int) delta, reason, reference);
        if (transfer) {
            append(product, destination, "TRANSFER", count, reason, reference);
        }
    }

    private void append(long product, long warehouse, String kind, int delta, String reason, UUID reference) {
        var movement = new Movement(product, warehouse, kind, delta, reason);
        movement.setTransferId(reference);
        movements.save(movement);
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseDto findWarehouseById(long id) {
        var w = warehouses.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sklad neexistuje."));
        return new WarehouseDto(w.getId(), w.getName(), w.getDescription());
    }
}
