package ro.tuc.ds2020.dtos;
import java.util.UUID;
import java.math.BigDecimal;
public record DeviceDTO(UUID id,String name,BigDecimal maxConsumption,String description,UUID assignedUserId) {}
