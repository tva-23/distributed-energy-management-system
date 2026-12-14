package ro.tuc.ds2020.entities;
import java.math.BigDecimal;
import java.util.UUID;
import jakarta.persistence.*;
@Entity @Table(name="devices")
public class Device {
    @Id private UUID id;
    @Column(nullable=false) private String name;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal maxConsumption;
    @Column(length=500) private String description;
    @Column private UUID assignedUserId;
    protected Device() {}
    public Device(UUID id,String name,BigDecimal maxConsumption,String description){
        this.id=id;this.name=name;this.maxConsumption=maxConsumption;this.description=description;
    }
    public UUID getId(){return id;}
    public String getName(){return name;}
    public BigDecimal getMaxConsumption(){return maxConsumption;}
    public String getDescription(){return description;}
    public UUID getAssignedUserId(){return assignedUserId;}
    public void update(String name,BigDecimal value,String description){this.name=name;this.maxConsumption=value;this.description=description;}
    public void assign(UUID userId){this.assignedUserId=userId;}
}
