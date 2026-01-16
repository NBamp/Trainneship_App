package myy803.traineeship_app.strategies.student;
import java.util.ArrayList;
import java.util.List;



import myy803.traineeship_app.domain_model.Skills;
import myy803.traineeship_app.dtos.TraineeshipPositionDto;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;


import myy803.traineeship_app.domain_model.TraineeshipPosition;
import myy803.traineeship_app.exceptions.PositionNotFoundException;
import myy803.traineeship_app.domain_model.Likes;
import myy803.traineeship_app.mappers.TraineeshipPositionMapper; 
import myy803.traineeship_app.mappers.LikesMapper;



public class SearchBasedOnInterests implements PositionSearchStrategy {

	@Autowired
	private TraineeshipPositionMapper traineeshipMapper;
	
	@Autowired
	private LikesMapper likesMapper;

	@Autowired
	private ModelMapper modelMapper;

	private void addSkillsAndInterests(TraineeshipPosition traineeshipPosition,TraineeshipPositionDto train) {
		if(traineeshipPosition.getSkills()!=null) {
			List<String> skills = new ArrayList<>();
			for(Skills skill : traineeshipPosition.getSkills()) {
				skills.add(skill.getSkill());
			}
			train.setSkills(skills);
		}
		if(traineeshipPosition.getInterests()!=null) {
			List<String> interests = new ArrayList<>();
			for(Likes interest: traineeshipPosition.getInterests()) {
				interests.add(interest.getInterest());
			}
			train.setInterests(interests);
		}
	}
	
	
	@Override
	public List<TraineeshipPositionDto> search(String username){

		List<Likes> student = likesMapper.findByStudentUsername(username);
		List<TraineeshipPositionDto> positions = new ArrayList<TraineeshipPositionDto>();

		for(TraineeshipPosition train:traineeshipMapper.findAll()){

			if(!train.getIsAssigned()) {
				int count = 0;
				for(Likes like : student){
					for(int i=0;i<train.getInterests().size();i++){
						if(train.getInterests().get(i).getInterest().equals(like.getInterest())){
							count++;
						}
					}
				}
				if(count==student.size()){
					TraineeshipPositionDto tr = modelMapper.map(train, TraineeshipPositionDto.class);
					addSkillsAndInterests(train, tr);
					tr.setCompanyUserName(train.getCompany().getName());
					positions.add(tr);
				}
			}

		}


		if(student.isEmpty()) {
			throw new PositionNotFoundException("Student has no interests");
		}else if(positions.isEmpty()){
			throw new PositionNotFoundException("There are no available positions based on student's interests");
		}
		else {
			return positions;
		}
	}
}
