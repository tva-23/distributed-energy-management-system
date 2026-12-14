package ro.tuc.ds2020.dtos;
import java.util.UUID;
import jakarta.validation.constraints.NotNull;
public record AssignDeviceDTO(@NotNull UUID userId) {}
