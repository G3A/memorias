package com.example.rulebook.tinas.rules;

import java.util.List;
import java.util.stream.Collectors;

import com.deliveredtechnologies.rulebook.annotation.Given;
import com.deliveredtechnologies.rulebook.annotation.Result;
import com.deliveredtechnologies.rulebook.annotation.Rule;
import com.deliveredtechnologies.rulebook.annotation.Then;
import com.deliveredtechnologies.rulebook.annotation.When;
import com.example.rulebook.tinas.ApplicantBean;

@Rule(order = 1)
public class Regla1 {

	@Given
	private List<ApplicantBean> applicants;

	@Result
	private List<ApplicantBean> resultados;

	@When
	public boolean when() {
		return applicants.stream().anyMatch(applicant -> applicant.getTinaDe3galones() == 0)
				&& applicants.stream().anyMatch(applicant -> applicant.getTinaDe4galones() == 0);
	}

	@Then
	public void then() {
		resultados = applicants.stream().map(application -> {
			ApplicantBean applicantBean = new ApplicantBean(3, 0);
			System.out.println("Llenar la tina de 3 gls (3,0)");
			return applicantBean;
		}).collect(Collectors.toList());
	}
}