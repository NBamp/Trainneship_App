	package myy803.traineeship_app.services;

import java.util.ArrayList;
import java.util.List;


import myy803.traineeship_app.domain_model.*;
import myy803.traineeship_app.dtos.StudentDto;
import myy803.traineeship_app.dtos.TraineeshipPositionDto;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import myy803.traineeship_app.exceptions.StudentNotFoundException;
import myy803.traineeship_app.mappers.StudentMapper;
import myy803.traineeship_app.mappers.TraineeshipPositionMapper;
import myy803.traineeship_app.strategies.student.*;
import myy803.traineeship_app.strategies.professor.*;



@Service
public class ICommitteeService implements CommitteeService {
	
	@Autowired
	private PositionSearchFactory posStrategy;
	
	@Autowired
	private SupervisorAssignmentFactory supStrategy;
	
	@Autowired
	private CompanyService companyService;
	
	@Autowired
	private ProfessorService professorService;
	
	@Autowired
	private StudentMapper studentMapper;
	
	@Autowired
	private TraineeshipPositionMapper traineeshipMapper;

    @Autowired
    private ModelMapper modelMapper;



	private void addSkillsAndInterests(TraineeshipPosition traineeshipPosition, TraineeshipPositionDto train) {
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

	private void addSkillsAndInterests(Student student, StudentDto stud) {
		if (!student.getSkills().isEmpty()) {
			List<String> skills = new ArrayList<>();
			for (Skills skill : student.getSkills()) {
				skills.add(skill.getSkill());
			}
			stud.setSkills(skills);
		}
		if (!student.getInterests().isEmpty()) {
			List<String> interests = new ArrayList<>();
			for (Likes interest : student.getInterests()) {
				interests.add(interest.getInterest());
			}
			stud.setInterests(interests);
		}
	}

	@Override
	public List<TraineeshipPositionDto> retrievePositionsForApplicant(String username,String strategy){
		if(studentMapper.findByUsername(username).isPresent()) {
			return posStrategy.create(strategy).search(username);
		}else {
			throw new StudentNotFoundException("Student with username "+ username + "not found");
		}
	}


	
	@Override
	public List<StudentDto> retrieveStudentsApplications(){
		List<StudentDto> students = new ArrayList<>();
		for(Student stud :studentMapper.findByLookingForTraineeship(true)){
			StudentDto student = modelMapper.map(stud , StudentDto.class);
			addSkillsAndInterests(stud,student);
			students.add(student);
		}
		return students;
	}
	
	@Override
	public void assignPosition(Integer posId,String studentUsername) {
		if(traineeshipMapper.findById(posId).isPresent() && studentMapper.findByUsername(studentUsername).isPresent()) {
			studentMapper.updateTraineeshipStudent(posId,studentUsername);
			studentMapper.updateCancelApplyForStudent(studentUsername);
			traineeshipMapper.updateTraineeshipisAssigned(posId);
		}
	}
	
	@Override
	public void assignSupervisor(Integer posId,String strategy) {
		supStrategy.create(strategy).assign(posId);  
	}
	
	@Override
	public List<TraineeshipPositionDto> listAssignedTraineeships(){

		ArrayList<TraineeshipPositionDto> positions = new ArrayList<TraineeshipPositionDto>();
		if(!traineeshipMapper.findByIsAssigned(true).isEmpty()) {
			for(TraineeshipPosition train: traineeshipMapper.findByIsAssigned(true)) {
				TraineeshipPositionDto tr = modelMapper.map(train, TraineeshipPositionDto.class);
				addSkillsAndInterests(train,tr);
				positions.add(tr);
			}
		}
		return positions;

	}
	
	@Override
	public void completeAssignedTraineeships(Integer positionId,String grade) {
		if(traineeshipMapper.findByTrainPosIdAndIsAssigned(positionId, true).isPresent()){
			traineeshipMapper.updateTraineeshipPassFailGrade(grade, positionId);
		}
	}
	
	
}
