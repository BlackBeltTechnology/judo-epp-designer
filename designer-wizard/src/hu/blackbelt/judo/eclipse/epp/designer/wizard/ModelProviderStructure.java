package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import hu.blackbelt.judo.meta.esm.namespace.Model;

public class ModelProviderStructure {
	
	private Model model;
	private int rank;
	
	@SuppressWarnings("restriction")
	public ModelProviderStructure(Model model, String rank) {
		this.model = model;
		try {
			this.rank = Integer.decode(rank);
		} catch (NumberFormatException e) {
			Activator.log.error("Cannot decode template model's rank");
		}
	}
	
	public Model getModel() {
		return model;
	}
	
	public int getRank() {
		return rank;
	}
	
}
