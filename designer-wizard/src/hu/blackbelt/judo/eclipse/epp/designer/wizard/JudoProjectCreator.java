package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.DEFAULT_TEMPLATE;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static java.util.UUID.randomUUID;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.util.URI;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException;

public abstract class JudoProjectCreator {

	/*
	 * To be able to finish this method:
	 *   TODO Create archetype for judo project (maybeee)
	 *   TODO Create project based on previously created archetype (maybeeeeee)
	 */

	public static void createProject(final String projectName, final String template, final ArrayList<IFile> modelTemplates) throws Exception {
		/*
		 * workspace/
		 * |---project/
		 *     |---model/
		 *         |---diagram.aird
		 *         |---model.model (-> template)
		 */

		/*
		 * Create project
		 */
		IProject project;
		try {
			project = getWorkspace().getRoot().getProject(projectName);
			project.create(new NullProgressMonitor());
			project.open(null);

			/*
			 * Create folders: /model
			 */
			IFolder modelFolder = project.getFolder("model");
			modelFolder.create(true, true, null);

			/*
			 * Create files: projectName.model, projectName.aird
			 */
			IFile modelFile = modelFolder.getFile(projectName + ".model");
			if (template.equals(DEFAULT_TEMPLATE)) {

				// create model
				File out = new File(projectName  + randomUUID().toString() + ".model");
				
				EsmModel esmModel = buildEsmModel()
						.uri(URI.createURI(out.toURI().toString()))
						.name(projectName)
						.build();
				
				esmModel.addContent(newModelBuilder().withName(projectName).build());
				esmModel.saveEsmModel();
				
				modelFile.create(new FileInputStream(out), true, null);
			} else {
				// load model
				for(IFile currentModelFile : modelTemplates) {
					if(currentModelFile.getFullPath().toString().equals(template)) {
						modelFile.create(new FileInputStream(currentModelFile.getLocation().toFile()), true, null);
						break;
					}
				}
			}
		} catch (CoreException | IOException | EsmValidationException e) {
			project = null;
			if(e instanceof CoreException) {
				throw new Exception("Unable to create new project: " + e.getMessage());
			} else if(e instanceof IOException) {
				throw new Exception("Unable to create temp model file: " + e.getMessage());
			} else if(e instanceof EsmValidationException) {
				throw new Exception("Unable to validate model: " + e.getMessage());
			}
		}
	}
}
