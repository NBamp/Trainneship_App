package myy803.traineeship_app.services;
import java.util.List;
import myy803.traineeship_app.dtos.StudentDto;
import myy803.traineeship_app.dtos.TraineeshipPositionDto;


public interface CommitteeService {

	List<TraineeshipPositionDto> retrievePositionsForApplicant(String applicantUsername, String strategy);
	List<StudentDto> retrieveStudentsApplications();
	void assignPosition(Integer posId,String studentUsername);
	void assignSupervisor(Integer posId,String strategy);
	List<TraineeshipPositionDto> listAssignedTraineeships();
	void completeAssignedTraineeships(Integer positionId,String grade);
}
