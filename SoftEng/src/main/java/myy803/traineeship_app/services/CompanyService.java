package myy803.traineeship_app.services;

import java.util.List;
import myy803.traineeship_app.dtos.CompanyDto;
import myy803.traineeship_app.dtos.TraineeshipPositionDto;
import myy803.traineeship_app.dtos.EvaluationDto;


public interface CompanyService{
	
	CompanyDto retrieveProfile(String username);
	void saveProfile(CompanyDto company);
	List<TraineeshipPositionDto> retrieveAvailablePositions(String username);
	void addPosition(TraineeshipPositionDto pos);
	void deletePosition(Integer posId);
	List<TraineeshipPositionDto> retrieveAssignedPositions(String username);
	//EvaluationDto evaluateAssignedPosition(Integer posId);
	void saveEvaluation(EvaluationDto evaluation);
	void deleteEvaluation(Integer posId);
	
	
}