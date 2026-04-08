package com.caio.pinho.dailyritual.progress.progress;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.caio.pinho.dailyritual.shared.security.AuthenticatedUser;

@RestController
@RequestMapping("/progress")
public class ProgressController {

	private final ProgressService progressService;

	public ProgressController(ProgressService progressService) {
		this.progressService = progressService;
	}

	@GetMapping("/dashboard")
	public DashboardResponse dashboard(@AuthenticationPrincipal AuthenticatedUser user) {
		return progressService.dashboard(user.userId());
	}

	@GetMapping("/plans/{planId}")
	public PlanProgressResponse planProgress(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long planId) {
		return progressService.planProgress(user.userId(), planId);
	}
}
