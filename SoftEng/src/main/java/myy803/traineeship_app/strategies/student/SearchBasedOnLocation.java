package myy803.traineeship_app.strategies.student;
import myy803.traineeship_app.domain_model.*;
import myy803.traineeship_app.dtos.TraineeshipPositionDto;
import myy803.traineeship_app.mappers.CompanyMapper;
import myy803.traineeship_app.mappers.StudentMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import myy803.traineeship_app.exceptions.PositionNotFoundException;

public class SearchBasedOnLocation implements PositionSearchStrategy {
	
	@Autowired
	private StudentMapper studentMapper;
	
	@Autowired
	private CompanyMapper companyMapper;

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
	
	public List<TraineeshipPositionDto> search(String username) {

		List<TraineeshipPositionDto> positions = new ArrayList<>();
		Optional<Student> stud = studentMapper.findByUsername(username);
		if(stud.get().getPreferredLocation()!=null) {
			for(Company comp:companyMapper.findAll()) {
				for(TraineeshipPosition train:comp.getTraineeshipPos()){
					if(!train.getIsAssigned()){
						TraineeshipPositionDto tr = modelMapper.map(train,TraineeshipPositionDto.class);
						addSkillsAndInterests(train,tr);
						tr.setCompanyUserName(train.getCompany().getName());
						positions.add(tr);
					}
				}
			}
		}

		if(!positions.isEmpty()) {
			Integer id = positions.getFirst().getTrainId();
			for (int i = 1; i < positions.size(); i++) {
				while (id.equals(positions.get(i).getTrainId())) {
					positions.remove(positions.get(i));
				}
				id = positions.get(i).getTrainId();
			}
		}
		if(positions.isEmpty()) {
			throw new PositionNotFoundException("There are no available positions based on student's preferred location");
		}else {
			return positions;
		}
		
	}

}
