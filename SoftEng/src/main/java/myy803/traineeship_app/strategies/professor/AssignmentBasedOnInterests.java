package myy803.traineeship_app.strategies.professor;

import java.util.List;
import java.util.Optional;

import myy803.traineeship_app.domain_model.Professor;
import myy803.traineeship_app.dtos.TraineeshipPositionDto;
import myy803.traineeship_app.mappers.ProfessorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import myy803.traineeship_app.mappers.TraineeshipPositionMapper;
import myy803.traineeship_app.mappers.LikesMapper;
import myy803.traineeship_app.domain_model.TraineeshipPosition;
import myy803.traineeship_app.domain_model.Likes;


public class AssignmentBasedOnInterests implements SupervisorAssignmentStrategy{
	
	@Autowired
	private TraineeshipPositionMapper traineeshipMapper;
	
	
	@Autowired
	private LikesMapper likesMapper;

	@Autowired
	private ProfessorMapper professorMapper;
	
	
	@Override
	public void assign(Integer positionId) {

		Optional<TraineeshipPosition> pos = traineeshipMapper.findById(positionId);
		if(pos.isPresent() && pos.get().getSupervisor()==null && pos.get().getIsAssigned()) {
			List<Likes> interest_array = likesMapper.findByTraineeshipPos_TrainPosId(pos.get().getTrainPosId());
			for(Professor prof:professorMapper.findAll()) {
				int count = 0;
				for(Likes like : interest_array){
					for(int i=0;i<prof.getInterests().size();i++){
						if(prof.getInterests().get(i).getInterest().equals(like.getInterest())){
							count++;
						}
					}
				}
				if(count==interest_array.size()){
					traineeshipMapper.updateTraineeshipProfessorUsername(prof.getUsername(), positionId);
					break;
				}
			}
		}
	}
	
	

}
