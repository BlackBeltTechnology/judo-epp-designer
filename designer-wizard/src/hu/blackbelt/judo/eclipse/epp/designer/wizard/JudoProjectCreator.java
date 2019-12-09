package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.DEFAULT_TEMPLATE;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.ByteArrayInputStream;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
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
		//IWorkspace workspace = getWorkspace();
		//IWorkspaceRoot root = getWorkspace().getRoot();
		IProject project = getWorkspace().getRoot().getProject(projectName);
		if(template.equals(DEFAULT_TEMPLATE)) {
			try {
				project.create(new NullProgressMonitor());
				project.open(null);
				
				
				//-------------------//
				//      FOLDERS      // TODO create necessary folders
				//___________________//
				IFolder folder = project.getFolder("testFolder");
				folder.create(true, true, null);
				
				
				//-----------------//
				//      FILES      // TODO create necessary files
				//_________________//
				IFile file = folder.getFile("testFile.txt");
				file.create(stringToByteArrayInputStream("testLine"), true, null);
				
				//openPerspective();
			} catch (CoreException e) {
				project = null;
			}
		} else {
			// TODO use template
		}
		
	}
	
	private static void openPerspective() {
		// TODO Open perspective exclusive to judo project (JNG-641)
	}
	
	private static ByteArrayInputStream stringToByteArrayInputStream(Object s) {
		return s != null ? new ByteArrayInputStream(s.toString().getBytes()) : null;
	}
}
