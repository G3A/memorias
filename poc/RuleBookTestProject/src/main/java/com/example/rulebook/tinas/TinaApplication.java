package com.example.rulebook.tinas;

import com.deliveredtechnologies.rulebook.Fact;
import com.deliveredtechnologies.rulebook.FactMap;
import com.deliveredtechnologies.rulebook.NameValueReferableMap;
import com.deliveredtechnologies.rulebook.model.runner.RuleBookRunner;

public class TinaApplication {
  public static void main(String args[]) {
    RuleBookRunner ruleBook = new RuleBookRunner("com.example.rulebook.tinas.rules");
    NameValueReferableMap facts = new FactMap();
    //ApplicantBean hecho1 = new ApplicantBean(3, 4, true);
    ApplicantBean hecho1 = new ApplicantBean(0, 0);
    facts.put(new Fact<>(hecho1));
    ruleBook.run(facts);
    ruleBook.getResult().ifPresent(result -> {System.out.println(result);}); //prints "Hello World"
  }
}