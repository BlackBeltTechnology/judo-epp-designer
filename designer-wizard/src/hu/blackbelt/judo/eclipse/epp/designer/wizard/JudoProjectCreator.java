package hu.blackbelt.judo.eclipse.epp.designer.wizard;


import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.DEFAULT_TEMPLATE;
import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.WORKSPACE_ROOT_LOCATION_STRING;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.ecoretools.design.ui.wizard.EcoreModelerWizard;
import org.eclipse.emf.importer.ui.EMFModelWizard;
import org.eclipse.ui.PlatformUI;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException;

public class JudoProjectCreator {
	// Only the class' methods can be used this way
	private JudoProjectCreator() {}
	
	/*
	 * To be able to finish this method:
	 * TODO Create archetype for judo project (maybe)
	 * TODO Create project based on previously created archetype (maybee)
	 * TODO Create a new entity diagram and open it for the user
	 */
	
	public static void createProject(final String projectName, final String template) throws IOException, EsmValidationException {
		/*
		 * workspace/
		 * |---project/
		 *     |---model/
		 *         |---diagram.aird
		 *         |---model.model (-> template)
		 */
		
		IProject project;
			try {
				project = getWorkspace().getRoot().getProject(projectName);
				project.create(new NullProgressMonitor());
				project.open(null);
				
				/*
				 *  Create folders:
				 *  model
				 */
				IFolder modelFolder = project.getFolder("model");
				modelFolder.create(true, true, null);
				
				if(template.equals(DEFAULT_TEMPLATE)) {
					/*
					 * Create files:
					 * .aird
					 * .model
					 */
					
					//create namespace model
					IFile modelFile = modelFolder.getFile(projectName + ".model");
					
					File temp = new File("temp");
					FileWriter out = new FileWriter(temp);
					out.append("<?xml version=\"1.0\" encoding=\"ASCII\"?>");
					out.append("<namespace:Model xmi:version=\"2.0\" xmlns:xmi=\"http://www.omg.org/XMI\" "
							+ "xmlns:namespace=\"http://blackbelt.hu/judo/meta/esm/namespace\"/>");
					out.append("");
					out.close();
					
					modelFile.create(new FileInputStream(temp), true, null);
					
					//create .arid for model
					EMFModelWizard aird = new EMFModelWizard();
					aird.setDefaultPath(modelFolder.getFullPath());
					aird.addPages();
					aird.init(PlatformUI.getWorkbench(), null);
					// TODO make wizard visible
					
					
				} else {
					// copy model to new project
				}
			} catch (CoreException e) {
				project = null;
			}	
	}
}
