package myy803.traineeship_app.dtos;


import org.springframework.stereotype.Component;
import lombok.Data;

@Data
@Component
public class CompanyDto{
	
	private String username;
	private String name;
	private String location;
	
	
	public CompanyDto() {}

	public CompanyDto(String username) {
		this.username = username;
		
	}
	
	@Override
	public String toString() {
		return "CompanyDto [username=" + username + ", name=" + name + ", location=" + location + "]";
	}
	
	
}