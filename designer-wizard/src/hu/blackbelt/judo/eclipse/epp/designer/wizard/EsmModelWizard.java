package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import java.io.File;
import java.nio.file.Paths;

import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;

/**
 * Custom wizard for creating judo projects with ESM model
 */
public class EsmModelWizard extends Wizard implements INewWizard {
	
	/**
     * Workspace's container.
     * With default (arguments/working directory) settings: /home/{user}
     */
    public static final File WORKSPACE_LOCATION = Paths.get("").toAbsolutePath().toFile();
    
    public static final String WORKSPACE_NAME = new String("designer_workspace");
    
    /**
     * Workspace directory.
     * With default (arguments/working directory) settings: /home/{user}/designer_workspace
     */
    public static final File WORKSPACE_DIR = new File(WORKSPACE_LOCATION, WORKSPACE_NAME);
    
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
    	createProject();
    	addPerspective();
        return true;
    }
    
	private void createProject() {
		/*
		 * To be able to finish this method:
		 * TODO Create archetype for judo project (maybe)
		 * TODO Create project based on previously created archetype (maybee)
		 * TODO Create a new entity diagram and open it for the user
		 * TODO Using template:
		 *  - new template
		 * 	- existing template
		 */

    	final String projectName = new String(pageOne.getProjectName());
    	final File projectDirectory = new File(WORKSPACE_DIR, projectName);
    	projectDirectory.mkdir();
    }
	
	private void addPerspective() {
		// TODO Open perspective exclusive to judo project
	}
	
    // ONLY FOR TESTING PORPOSES 'CUS ECLIPSE IS ******* SLOW
    // public static void main(String[] args) {}
	
}
