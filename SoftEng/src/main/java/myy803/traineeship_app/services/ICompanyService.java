package myy803.traineeship_app.services;

import java.util.Optional;
import java.util.List;

import java.util.ArrayList;

import myy803.traineeship_app.domain_model.*;
import myy803.traineeship_app.dtos.*;
import myy803.traineeship_app.exceptions.ProfessorNotFoundException;
import myy803.traineeship_app.mappers.*;
import myy803.traineeship_app.exceptions.CompanyNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;





@Service
public class ICompanyService implements CompanyService{
	
	@Autowired
	private CompanyMapper companyMapper;
	
	@Autowired 
	private TraineeshipPositionMapper traineeshipMapper;
	
	@Autowired
	private EvaluationMapper evaluationMapper;

	@Autowired
	private LikesMapper likesMapper;

	@Autowired
	private SkillMapper skillMapper;


	private boolean type;
	
	@Autowired 
	private ModelMapper modelMapper;
	
	public ICompanyService(ModelMapper modelMapper){
		this.modelMapper = modelMapper;
		this.modelMapper.addMappings(skipModifiedFieldsMap1);
		this.modelMapper.addMappings(skipModifiedFieldsMap2);
		this.modelMapper.addMappings(skipModifiedFieldsMap3);
	}
	
	
	
	PropertyMap<TraineeshipPositionDto, TraineeshipPosition> skipModifiedFieldsMap1 = new PropertyMap<TraineeshipPositionDto, TraineeshipPosition>() {
		  protected void configure() {
			 skip().setSkills(null);
			 skip().setStudent(null);
		     skip().setCompany(null);
		     skip().setSupervisor(null);
		     skip().setEvaluations(null);
		     
		  }
	};

	PropertyMap<TraineeshipPosition, TraineeshipPositionDto> skipModifiedFieldsMap2 = new PropertyMap<TraineeshipPosition, TraineeshipPositionDto>() {
		protected void configure() {
			skip().setSkills(null);
			skip().setInterests(null);
		}
	};


	PropertyMap<EvaluationDto, Evaluation> skipModifiedFieldsMap3 = new PropertyMap<EvaluationDto,Evaluation>() {
		  protected void configure() {
			 skip().setEvalId(null);
		     skip().setTraineeship(null);
		  
		  }
	};

	private void addSkillsAndInterests(TraineeshipPositionDto traineeship, TraineeshipPosition train) {
		if(traineeship.getSkills()!=null) {
			for(String skill : traineeship.getSkills()) {
				skillMapper.save(new Skills(skill,train));
			}
		}
		if(traineeship.getInterests()!=null) {
			for(String interest: traineeship.getInterests()) {
				likesMapper.save(new Likes(interest,train));
			}
		}

	}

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
	public CompanyDto retrieveProfile(String username) {
		Optional<Company> company= companyMapper.findByUsername(username);
		if(company.isPresent()) {
            return modelMapper.map(company.get(),CompanyDto.class);
		}
		throw new ProfessorNotFoundException("Professor with username " + username + " not found");
	}

	
	@Override
	public void saveProfile(CompanyDto company) {
		if(company.getUsername()!=null) {
			Company comp = modelMapper.map(company,Company.class);
			companyMapper.save(comp);
		}else {
			throw new CompanyNotFoundException("Company Profile with username doesnt exist!");
		}
	}
	
	
		
	
	@Override
	public List<TraineeshipPositionDto> retrieveAvailablePositions(String username){
		Optional<Company> comp = companyMapper.findByUsername(username);
		ArrayList<TraineeshipPositionDto> positions = new ArrayList<TraineeshipPositionDto>();
		if(comp.isPresent() && !traineeshipMapper.findByCompanyUsernameAndIsAssigned(comp.get().getUsername(),false).isEmpty()) {
			for(TraineeshipPosition train: traineeshipMapper.findByCompanyUsernameAndIsAssigned(comp.get().getUsername(),false)){
				TraineeshipPositionDto tr = modelMapper.map(train, TraineeshipPositionDto.class);
				addSkillsAndInterests(train,tr);
				positions.add(tr);
			}
		}
		return positions;
		
	}
	
	@Override
	public List<TraineeshipPositionDto> retrieveAssignedPositions(String username){
		Optional<Company> comp = companyMapper.findByUsername(username);
		ArrayList<TraineeshipPositionDto> positions = new ArrayList<TraineeshipPositionDto>();
		if(comp.isPresent() && !traineeshipMapper.findByCompanyUsernameAndIsAssigned(comp.get().getUsername(),true).isEmpty()) {
			for(TraineeshipPosition train: traineeshipMapper.findByCompanyUsernameAndIsAssigned(comp.get().getUsername(),true)){
				TraineeshipPositionDto tr = modelMapper.map(train, TraineeshipPositionDto.class);
				addSkillsAndInterests(train,tr);
				positions.add(tr);
			}

		}
		return positions;
	}

	
	
	@Override
	public void addPosition(TraineeshipPositionDto pos) {
		Optional<Company> comp = companyMapper.findByUsername(pos.getCompanyUserName());
		if(comp.isPresent() && pos.getTitle()!=null) {
			TraineeshipPosition position = modelMapper.map(pos,TraineeshipPosition.class);
			position.setIsAssigned(false);
			addSkillsAndInterests(pos, position);
			position.setCompany(comp.get());
			traineeshipMapper.save(position);
		}
		else {
			throw new CompanyNotFoundException("Company Profile with username "+pos.getCompanyUserName()+" doesnt exist" );
		}
		
		
	}
	
	@Override
	public void deletePosition(Integer posId) {
		traineeshipMapper.findById(posId).ifPresent(traineeshipMapper::delete);
	}
	
	
	/*@Override
	public EvaluationDto evaluateAssignedPosition(Integer posId) {
		if(traineeshipMapper.findByTrainPosIdAndIsAssigned(posId, true).isPresent() && evaluationMapper.countByTraineeshipTrainPosId(posId)<=1 && !type) {
			type = true;
			return new EvaluationDto(posId);
		}else if(type) {
			throw new CompanyNotFoundException("Cannot make another evaluation");
		}
		throw new CompanyNotFoundException("Assigned traineeship position is not valid");
	}*/
	
	
	@Override
	public void saveEvaluation(EvaluationDto evaluation) {
		Optional<TraineeshipPosition> pos = traineeshipMapper.findById(evaluation.getTrainId());
		if(pos.isPresent()) {
			Evaluation eval = modelMapper.map(evaluation, Evaluation.class);
			eval.setTraineeship(pos.get());
			evaluationMapper.save(eval);
		}else {
			throw new CompanyNotFoundException("Assigned traineeship position is not valid");
		}
	}
	
	
	
	@Override
	public void deleteEvaluation(Integer posId) {
		Optional<Evaluation> eval = evaluationMapper.findByTraineeshipTrainPosId(posId);
        eval.ifPresent(evaluation -> evaluationMapper.deleteByEvalId(evaluation.getEvalId()));
	}
}
