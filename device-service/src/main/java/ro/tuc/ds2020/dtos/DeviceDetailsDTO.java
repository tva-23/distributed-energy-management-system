package ro.tuc.ds2020.dtos;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record DeviceDetailsDTO(
    @NotBlank String name,
    @NotNull @DecimalMin(value="0.01") BigDecimal maxConsumption,
    String description
) {}
