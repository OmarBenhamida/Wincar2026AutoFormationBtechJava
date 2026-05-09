package com.benhamida.wincar.auth.clientApi;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.benhamida.wincar.auth.model.Collaborateur;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@FeignClient(name = "WINCAR-TRANSVERSE-SERVICE")
public interface TransverseRestClient {

	@GetMapping("/collaborateurs/{id}")
	@CircuitBreaker(name = "collaborateurService", fallbackMethod = "getDefaultCustumer")
	Collaborateur findCollaborateurById(@PathVariable Long id);
	
	@GetMapping("/collaborateurs/username/{username}")
	@CircuitBreaker(name = "collaborateurService", fallbackMethod = "getDefaultCustumer")
	Collaborateur findCollaborateurByUsername(@PathVariable String username);

	@GetMapping("/collaborateurs")
	@CircuitBreaker(name = "collaborateurService", fallbackMethod = "getDefaultAllCustumer")
	List<Collaborateur> getAllCollaborateur();

	default Collaborateur getDefaultCustumer(Long id, Exception exception) {
		Collaborateur colab = new Collaborateur();
		colab.setId(id);
		colab.setNom("Pas disponible");
		colab.setPrenom("Pas disponible");
		colab.setEmail("Pas disponible");
		colab.setTelephone("Pas disponible");
		colab.setRole("Pas disponible");
		colab.setUsername("Pas disponible");
		colab.setPassword("Pas disponible");
		return colab;
	}
	
	default Collaborateur getDefaultCustumer(String username, Throwable exception) {
	    Collaborateur colab = new Collaborateur();
	    colab.setId(null);
	    colab.setNom("Fallback");
	    colab.setPrenom("Fallback");
	    colab.setEmail("fallback@example.com");
	    colab.setTelephone("0000000000");
	    colab.setRole("UNKNOWN");
	    colab.setUsername(username);
	    colab.setPassword("****");
	    return colab;
	}


	default List<Collaborateur> getDefaultAllCustumer(Exception exception) {

		return List.of();
	}

}
