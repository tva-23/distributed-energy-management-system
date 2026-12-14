package ro.tuc.ds2020.dtos;
import java.util.UUID;
import ro.tuc.ds2020.entities.Role;
public record AuthResponse(String token,UUID userId,String username,Role role){}
