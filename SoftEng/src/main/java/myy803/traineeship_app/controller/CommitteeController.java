package myy803.traineeship_app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.modelmapper.ModelMapper;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import myy803.traineeship_app.services.CommitteeService;




@Controller
@RequestMapping("/committee")
public class CommitteeController {
	
	private static final String PROFILE = "committee/traineeship_applications";
	
	private static final String MESSAGE = "MESSAGE";

	private static final String PROGRESS = "committee/in_progress_traineeships";
	
	@Autowired
	private CommitteeService committeeService;
	
	@Autowired
	private ModelMapper modelMapper;
	
	@GetMapping("/Dashboard")
	public String getCommitteeDashboard() {
		return "committee/dashboard";
	}
	
	@GetMapping("/StudentsApplication")
	public String listTraineeshipApplications(Model model) {
		model.addAttribute("students_list",committeeService.retrieveStudentsApplications());
		return "committee/student_positions";

	}



	@GetMapping("/Position/{id}/{strategy}")
	public String findPositions(@PathVariable("id") String username,@PathVariable("strategy") String strategy,Model model) {
		model.addAttribute("positions_list",committeeService.retrievePositionsForApplicant(username, strategy));
		model.addAttribute("id", username);
		return PROFILE;
		
	}
	
	@PostMapping("AssignPosition/{id}/{username}")
	public String assignPosition(@PathVariable("id") Integer id,@PathVariable("username") String username,Model model) {
		committeeService.assignPosition(id, username);
		model.addAttribute(MESSAGE,"Position is assigned to username "+username);
		return "committee/in_progress_traineeships";
	}

	@GetMapping("AssignedTraineeships")
	public String assignPositionsList(Model model) {
		model.addAttribute("assigned_position_list",committeeService.listAssignedTraineeships());
		return "committee/in_progress_traineeships";
	}
	
	@PostMapping("AssignSupervisor/{id}/{strategy}")
	public String assignSupervisor(@PathVariable("id") Integer id,@PathVariable("strategy") String strategy,Model model) {
		committeeService.assignSupervisor(id, strategy);
		model.addAttribute(MESSAGE,"A supervisor is assigned to position");
		model.addAttribute("assigned_positions_list",committeeService.listAssignedTraineeships());
		return "committee/in_progress_traineeships";
	}
	

	
	@PostMapping("AssignEvaluations/{id}/{Grade}")
	public String completeAssignedTraineeships(@PathVariable("id") Integer id,@PathVariable("Grade") String grade,Model model) {
		committeeService.completeAssignedTraineeships(id,grade);
		model.addAttribute(MESSAGE,"Evaluations are assigned");
		return "committee/in_progress_traineeships";
	}
	
}
