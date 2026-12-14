package ro.tuc.ds2020.dtos.builders;
import ro.tuc.ds2020.dtos.DeviceDTO;
import ro.tuc.ds2020.entities.Device;
public final class DeviceBuilder {
    private DeviceBuilder(){}
    public static DeviceDTO toDTO(Device d){
        return new DeviceDTO(d.getId(),d.getName(),d.getMaxConsumption(),d.getDescription(),d.getAssignedUserId());
    }
}
