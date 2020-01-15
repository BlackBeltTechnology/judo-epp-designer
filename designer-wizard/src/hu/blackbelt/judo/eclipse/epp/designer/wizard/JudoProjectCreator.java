package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.NEW_TEMPLATE;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.loadEsmModel;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static java.util.UUID.randomUUID;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;
import static org.eclipse.emf.common.util.URI.createURI;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.ui.tools.api.project.ModelingProjectManager;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

public class JudoProjectCreator {

	private IProject project;
	private IFolder modelFolder;
	private IFile modelFile;
	private Session representation;

	public void createProject(IWizardContainer wizardContainer, final String projectName, final String template,
			final ArrayList<IFile> modelTemplates) throws Exception {
		createProject(wizardContainer, projectName, template.equals(NEW_TEMPLATE), template, modelTemplates);
	}

	private void createProject(IWizardContainer wizardContainer, final String projectName,
			final Boolean createNew, final String template, final ArrayList<IFile> modelTemplates) throws Exception {

		try {
			/*
			 * Create project
			 */
			project = getWorkspace().getRoot().getProject(projectName);
			project.create(new NullProgressMonitor());
			project.open(null);

			/*
			 * Create folder: /model
			 */
			modelFolder = project.getFolder("model");
			modelFolder.create(true, true, null);

			/*
			 * Create file: projectName.model
			 */
			modelFile = modelFolder.getFile(projectName + ".model");
			File tempModel = new File(projectName + randomUUID().toString() + ".model");
			EsmModel esmModel;

			if (createNew) {
				// create model
				esmModel = buildEsmModel()
						.uri(createURI(tempModel.toURI().toString()))
						.name(projectName)
						.build();
				esmModel.addContent(newModelBuilder()
							.withName(projectName)
							.build());
			} else {
				// load model
				IFile selectedModelFile = null, current;
				Iterator<IFile> it = modelTemplates.iterator();
				Boolean l = false;
				while (!l && it.hasNext()) {
					current = it.next();
					if (current.getFullPath().toString().equals(template)) {
						l = true;
						selectedModelFile = current;
					}
				}
				if (!l) {
					throw new FileNotFoundException();
				}
				esmModel = loadEsmModel(esmLoadArgumentsBuilder()
						.uri(createURI(tempModel.toURI().toString()))
						.file(selectedModelFile.getLocation().toFile())
						.name(projectName)
						.build());
			}

			esmModel.saveEsmModel();
			modelFile.create(new FileInputStream(tempModel), true, null);
			tempModel.delete();

			/*
			 * Create file: projectName.aird
			 */
			createAird(wizardContainer, project);
			//TODO attach model to representation file
			
		} catch (Exception e) {
			project.delete(true, null);
			project = null;
			throw e;
		}
	}

	public void createAird(IWizardContainer wizard, IProject project) throws Exception {
		wizard.run(true, false, new IRunnableWithProgress() {

			@Override
			public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
				try {
					representation = ModelingProjectManager.INSTANCE.createLocalRepresentationsFile(project, monitor);
				} catch (final CoreException e) {
					throw new InvocationTargetException(e);
				}
			}
			
		});
	}
}
