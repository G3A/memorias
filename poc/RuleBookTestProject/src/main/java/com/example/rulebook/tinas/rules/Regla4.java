package com.example.rulebook.tinas.rules;

import java.util.List;
import java.util.stream.Collectors;

import com.deliveredtechnologies.rulebook.annotation.Given;
import com.deliveredtechnologies.rulebook.annotation.Result;
import com.deliveredtechnologies.rulebook.annotation.Rule;
import com.deliveredtechnologies.rulebook.annotation.Then;
import com.deliveredtechnologies.rulebook.annotation.When;
import com.example.rulebook.tinas.ApplicantBean;

@Rule(order = 4)
public class Regla4 {

	@Given
	private List<ApplicantBean> applicants;

	@Result
	private List<ApplicantBean> resultados;

	@When
	public boolean when() {
		return applicants.stream().anyMatch(applicant -> applicant.getTinaDe3galones() == 0)
				&& applicants.stream().anyMatch(applicant -> applicant.getTinaDe4galones() == 4);
	}

	@Then
	public void then() {
		resultados = applicants.stream().map(application -> {
			ApplicantBean applicantBean = new ApplicantBean(3, 1);
			System.out.println("Vaciar la tina de 4 gls en la de 3 gls (3,1)");
			return applicantBean;
		}).collect(Collectors.toList());
	}
}