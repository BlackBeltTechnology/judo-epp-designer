package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.util.URI;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.ui.tools.api.project.ModelingProjectManager;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;

public class JudoProjectCreator {

	private IProject project;
	private IFolder modelFolder;
	private IFile modelFile;
	private Session representation;

	public void createProject(IWizardContainer wizardContainer, final String projectName, final Model template) throws Exception {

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
			
			EsmModelResourceSupport esmModel = EsmModelResourceSupport.esmModelResourceSupportBuilder()
					 .uri(URI.createFileURI(modelFile.getLocation().toFile().getAbsolutePath()))
					 .build();			

			template.setName(projectName);
			esmModel.addContent(template);
			esmModel.saveEsm();;
			

			/*
			 * Create file: projectName.aird
			 */
			createAird(wizardContainer, project);
			//TODO attach model to representation file
			
			project.refreshLocal( IResource.DEPTH_INFINITE, new NullProgressMonitor() );
			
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
