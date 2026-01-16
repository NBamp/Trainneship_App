package myy803.traineeship_app.dtos;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Component
public class TraineeshipPositionDto {
	
	private Integer trainId;
	private String title;
	private String description;
	private LocalDate fromDate;
	private LocalDate toDate;
	private List<String> interests;
	private List<String> skills;
	private String studentLogBook;
	private Boolean isAssigned;
	private String supervisorUsername;
	private String companyUserName;
	private String studentUsername;
	private static int count = 0;


	public TraineeshipPositionDto(String companyUserName) {
		this.trainId = ++count;
		this.companyUserName = companyUserName;
		this.skills = new ArrayList<String>();
		this.interests = new ArrayList<String>();
	}


	
	
}
