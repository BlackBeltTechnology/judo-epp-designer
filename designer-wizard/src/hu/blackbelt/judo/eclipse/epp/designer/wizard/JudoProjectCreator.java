package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.Optional;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IProjectDescription;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.sirius.business.api.dialect.DialectManager;
import org.eclipse.sirius.business.api.modelingproject.ModelingProject;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.ui.tools.api.project.ModelingProjectManager;
import org.eclipse.sirius.viewpoint.description.RepresentationDescription;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.LoadArguments;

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
			project = ModelingProjectManager.INSTANCE.createNewModelingProject(projectName, null, true, new NullProgressMonitor());			
			project.open(new NullProgressMonitor());

			/*
			 * Create folder: /model
			 */
			modelFolder = project.getFolder("model");
			modelFolder.create(true, true, null);

			/*
			 * Create file: projectName.model
			 */
			modelFile = modelFolder.getFile(projectName + ".model");
		
			URI modelUri = URI.createFileURI(modelFile.getLocation().toFile().getAbsolutePath());
			
			EsmModelResourceSupport esmModel = EsmModelResourceSupport.esmModelResourceSupportBuilder()
					 .uri(modelUri)
					 .build();			

			template.setName(projectName);
			esmModel.addContent(template);
			esmModel.saveEsm();;
			
			// Reloading model
			Optional<Model> created = EsmModelResourceSupport.esmModelResourceSupportBuilder()
					 .uri(modelUri)
					 .build()
					 .loadEsm(LoadArguments.esmLoadArgumentsBuilder()
							 .uri(modelUri)).getStreamOfEsmNamespaceModel().findFirst();			

			if (created.isPresent()) {
				/* TODO: Make it work 
		        URI representationsURI = URI.createPlatformResourceURI(project.getFullPath().append(ModelingProject.DEFAULT_REPRESENTATIONS_FILE_NAME).toString(), true);
				Session session = SessionManager.INSTANCE.getExistingSession(representationsURI);

				DialectManager.INSTANCE.getAllRepresentations(session);
				RepresentationDescription description = getRepresentationDescription(created.get(), session, "");

				DialectManager.INSTANCE.createRepresentation("Default Entity Diagram", created.get(), description, session, new NullProgressMonitor());				
				*/
			}
			
            // Refresh workspace
			project.refreshLocal( IResource.DEPTH_INFINITE, new NullProgressMonitor() );

			
		} catch (Exception e) {
			project.delete(true, null);
			project = null;
			throw e;
		}
	}
	
	/**
	 * Get a representation description.
	 *
	 * @param eObject
	 *            Semantic object
	 * @param session
	 *            Session
	 * @param representationDescriptionId
	 *            Representation description id
	 * @return Representation description
	 */
	public static RepresentationDescription getRepresentationDescription(EObject eObject, Session session,
			String representationDescriptionId) {
		final Collection<RepresentationDescription> representationDescriptions = DialectManager.INSTANCE
				.getAvailableRepresentationDescriptions(session.getSelectedViewpoints(false), eObject);
		for (final RepresentationDescription representationDescription : representationDescriptions) {
			if (representationDescriptionId.equals(representationDescription.getName())) {
				return representationDescription;
			}
		}
		return null;
	}
	 
}
