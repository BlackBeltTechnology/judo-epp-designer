package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.DEFAULT_TEMPLATE_NAME;
import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.WORKSPACE_STR;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.IWorkspaceRoot;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;

public class JudoProjectCreator {
	// Only the class' methods can be used this way
	private JudoProjectCreator() {}
	
	/*
	 * To be able to finish this method:
	 * TODO Create archetype for judo project (maybe)
	 * TODO Create project based on previously created archetype (maybee)
	 * TODO Create a new entity diagram and open it for the user
	 */
	
	public static void createProject(final String projectName, final String template) {
		if(template.equals(DEFAULT_TEMPLATE_NAME)) {
			IWorkspace workspace = getWorkspace();
	        IWorkspaceRoot root = workspace.getRoot();
	        IProject project = root.getProject(projectName);
			try {
				project.create(new NullProgressMonitor());
				project.open(null);
				// TODO add files to project
				//IFile file = project.getFile(projectName + "text.txt");
				
				
				// TODO open special perspective
				openPerspective();
			} catch (CoreException e) {
				project = null;
			}
		} else {
			// TODO use template
		}
		
	}
	
	private static void openPerspective() {
		// TODO Open perspective exclusive to judo project
	}
}
