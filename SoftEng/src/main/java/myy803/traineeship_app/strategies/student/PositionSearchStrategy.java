package myy803.traineeship_app.strategies.student;
import java.util.List;

import myy803.traineeship_app.dtos.TraineeshipPositionDto;

public interface PositionSearchStrategy {
	
	List<TraineeshipPositionDto> search(String username);
}
