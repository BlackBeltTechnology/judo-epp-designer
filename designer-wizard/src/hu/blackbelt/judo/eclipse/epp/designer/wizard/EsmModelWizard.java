package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.JudoProjectCreator.createProject;

import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;

/**
 * Custom wizard for creating judo projects with ESM model
 */
public class EsmModelWizard extends Wizard implements INewWizard {
	protected EsmModelWizardPageOne pageOne;
	
	public EsmModelWizard() {
		super();
        setNeedsProgressMonitor(true);
	}

	@Override
	public void init(IWorkbench workbench, IStructuredSelection selection) {}
	
	@Override
    public String getWindowTitle() {
        return "Creating new Judo project";
    }

    @Override
    public void addPages() {
        pageOne = new EsmModelWizardPageOne();
        addPage(pageOne);
    }

    @Override
    public boolean performFinish() {
    	createProject(pageOne.getProjectName(), pageOne.getTemplate());
        return true;
    }

    // ONLY FOR TESTING PORPOSES 'CUS ECLIPSE IS ******* SLOW
    //public static void main(String[] args) {}
	
}
