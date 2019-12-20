package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.DEFAULT_TEMPLATE;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static java.util.UUID.randomUUID;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.util.URI;

import hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

public abstract class JudoProjectCreator {

	/*
	 * To be able to finish this method:
	 *   TODO Create archetype for judo project (maybeee)
	 *   TODO Create project based on previously created archetype (maybeeeeee)
	 */

	public static void createProject(final String projectName, final String template) throws Exception {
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
			 * Create folders: model
			 */
			IFolder modelFolder = project.getFolder("model");
			modelFolder.create(true, true, null);

			if (template.equals(DEFAULT_TEMPLATE)) {
				/*
				 * Create files: projectName.model, projectName.aird
				 */

				// create namespace model
				// Temporary solution -> should use model builder instead
				IFile modelFile = modelFolder.getFile(projectName + ".model");
				File out = new File(projectName  + randomUUID().toString() + ".model");
				
				EsmModel esmModel = buildEsmModel()
						.uri(URI.createURI(out.toURI().toString()))
						.name(projectName)
						.build();
				
				esmModel.addContent(NamespaceBuilders.newModelBuilder().withName(projectName).build());
				esmModel.saveEsmModel();
				
				modelFile.create(new FileInputStream(out), true, null);
				
				// create .aird for model
				
			} else {
				// copy model to new project
			}
		} catch (CoreException e) {
			project = null;
			throw new Exception("Unable to create new project: " + e.getMessage());
		} catch (IOException e) {
			throw new Exception("Unable to create temp file for the model: " + e.getMessage());
		}
	}
}
