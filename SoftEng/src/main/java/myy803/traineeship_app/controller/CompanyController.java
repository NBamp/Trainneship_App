package myy803.traineeship_app.controller;

import java.util.ArrayList;
import java.util.List;


import myy803.traineeship_app.mappers.TraineeshipPositionMapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import myy803.traineeship_app.services.CompanyService;
import myy803.traineeship_app.dtos.CompanyDto;
import myy803.traineeship_app.dtos.EvaluationDto;
import myy803.traineeship_app.dtos.TraineeshipPositionDto;


@Controller
@RequestMapping("/company")
public class CompanyController {

	private static final String PROFILE = "company/profile";
	
	private static final String MESSAGE = "MESSAGE";
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private CompanyService companyService;
    @Autowired
    private TraineeshipPositionMapper traineeshipPositionMapper;

	@GetMapping("/Dashboard")
	public String getCompanyDashboard(@RequestParam(required = false) String flag, Model model) {
		if(flag!= null){
			model.addAttribute("flag", flag);
		}
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		model.addAttribute("username",authentication.getName());
		return "company/dashboard";
		
	}
	
	@GetMapping("/Profile")
	public String retrieveProfile(Model model) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		model.addAttribute("retrieve_company",companyService.retrieveProfile(authentication.getName()));
		return PROFILE;
	}
	
	@GetMapping("/AddProfile")
	public String createNewProfile(Model model) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		CompanyDto companyDto = new CompanyDto();
		companyDto.setUsername(authentication.getName());
		model.addAttribute("company",companyDto);
		return "company/formCompany";
	}
	
	@PostMapping("/SaveProfile")
	public String saveProfile(@ModelAttribute("company")CompanyDto company,Model theModel) {
		companyService.saveProfile(company);
		theModel.addAttribute(MESSAGE,"Company "+ company.getName()+ "saved successfully!");
		theModel.addAttribute("flag","True");
		return "company/dashboard";
	}
	
	@GetMapping("/AvailableList")
	public String listAvailablePositions(Model model) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		model.addAttribute("available_list",companyService.retrieveAvailablePositions(authentication.getName()));
		return "company/available";
	}
	
	@GetMapping("/AssignedList")
	public String listAssignedPositions(Model model) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		model.addAttribute("assigned_list",companyService.retrieveAssignedPositions(authentication.getName()));
		return "company/assigned";
	}


	@GetMapping("/FormPosition")
	public String showPositionForm(Model model) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		model.addAttribute("position",new TraineeshipPositionDto(authentication.getName()));
		return "company/formPosition";
	}
	
	@PostMapping("/AddPosition")
	public String savePosition(@ModelAttribute("position") TraineeshipPositionDto pos,Model model) {
		companyService.addPosition(pos);
		model.addAttribute(MESSAGE,"Position with  title "+ pos.getTitle() +" successfully added!");
		model.addAttribute("retrieve_company",companyService.retrieveProfile(pos.getCompanyUserName()));
		return PROFILE;
	}

	@GetMapping("/Evaluate/{id}")
	public String evaluateAssignedTraineeship(@PathVariable("id") Integer posId,Model model) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		List<Integer> positions = new ArrayList<Integer>();
		for(TraineeshipPositionDto train: companyService.retrieveAssignedPositions(authentication.getName())){
			positions.add(train.getTrainId());
		}
		if(!positions.contains(posId)){
			model.addAttribute(MESSAGE,"Train id is not valid");
			return "company/assigned";
		}
		model.addAttribute("evaluation",new EvaluationDto(posId));
		return "company/formEvaluate";
	}
	
	@PostMapping("/AddEvaluation")
	public String saveEvaluation(@ModelAttribute("evaluation") EvaluationDto eval,Model model) {
		companyService.saveEvaluation(eval);
		model.addAttribute(MESSAGE, "Evaluation is saved");
		return "redirect:/company/AssignedList";
	}
	
	@DeleteMapping("/DeletePosition/{id}")
	public String deletePosition(@PathVariable("id") Integer posId,Model model) {
		companyService.deletePosition(posId);
		model.addAttribute(MESSAGE,"Traineeship position is deleted");
		return "company/available";
	}
	
	@DeleteMapping("/DeleteEvaluation/{id}")
	public String deleteEvaluation(@PathVariable("id") Integer posId,Model model) {
		companyService.deleteEvaluation(posId);
		model.addAttribute(MESSAGE,"Evaluation is deleted");
		return PROFILE;
	}
	
	
	
	
}
