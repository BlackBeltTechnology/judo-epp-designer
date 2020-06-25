package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.sirius.business.api.dialect.DialectManager;
import org.eclipse.sirius.business.api.dialect.command.CreateRepresentationCommand;
import org.eclipse.sirius.business.api.helper.SiriusResourceHelper;
import org.eclipse.sirius.business.api.modelingproject.ModelingProject;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.tools.api.command.semantic.AddSemanticResourceCommand;
import org.eclipse.sirius.ui.business.api.dialect.DialectUIManager;
import org.eclipse.sirius.ui.business.api.viewpoint.ViewpointSelection;
import org.eclipse.sirius.ui.business.api.viewpoint.ViewpointSelectionCallbackWithConfimation;
import org.eclipse.sirius.ui.business.internal.commands.ChangeViewpointSelectionCommand;
import org.eclipse.sirius.ui.tools.api.project.ModelingProjectManager;
import org.eclipse.sirius.viewpoint.DRepresentation;
import org.eclipse.sirius.viewpoint.description.RepresentationDescription;
import org.eclipse.sirius.viewpoint.description.Viewpoint;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;

@SuppressWarnings("restriction")
public class JudoProjectCreator {

	private IProject project;
	private IFolder modelFolder;

	public void createProject(
			final IWizardContainer wizardContainer,
			final String projectName, 
			final Model templateModel, 
			final Boolean demoAccessPoint, 
			final String groupID,
			final String artifactID,
			final IProgressMonitor monitor) throws Exception {

		try {
			/*
			 * Create project
			 */
			project = ModelingProjectManager.INSTANCE.createNewModelingProject(projectName, null, true, monitor);
            ModelingProject nature = (ModelingProject) project.getNature(ModelingProject.NATURE_ID);
			project.open(monitor);

			/*
			 * Create folder: /model
			 */
			modelFolder = project.getFolder("model");
			modelFolder.create(true, true, monitor);

			/*
			 * Create file: projectName.model
			 */	
			URI modelUri = URI.createPlatformResourceURI(modelFolder.getFullPath().append(projectName + ".model").toString(), true);
			
			EsmModelResourceSupport esmModel = EsmModelResourceSupport.esmModelResourceSupportBuilder()
					 .uri(modelUri)
					 .build();			

			
			Model newTemplateModel = EcoreUtil.copy(templateModel);			
			newTemplateModel.setName(projectName);
			newTemplateModel.setDemoAccessPoint(demoAccessPoint);

			esmModel.addContent(newTemplateModel);
			
			esmModel.saveEsm();
			
			/************************************/

			/*
			 * Get the project related URI
			 */
			Session session = nature.getSession();
			
			/*
			 * Add resource to representation as semantic resource to session
			 */
			AddSemanticResourceCommand addCommandToSession = new AddSemanticResourceCommand(session, modelUri, monitor );
			session.getTransactionalEditingDomain().getCommandStack().execute(addCommandToSession);
			session.save(monitor);


			/*
			 * Find and add viewpoint
			 */
			Set<Viewpoint> availableViewpoints = ViewpointSelection.getViewpoints("model");
			if(availableViewpoints.isEmpty())
				throw new Exception("Could not found viewport for model file extension ");

			Set<Viewpoint> viewpoints = new HashSet<Viewpoint>();
			for(Viewpoint p : availableViewpoints)
				viewpoints.add(SiriusResourceHelper.getCorrespondingViewpoint(session, p));

			ViewpointSelection.Callback callback = new ViewpointSelectionCallbackWithConfimation();
			 
			RecordingCommand command = new ChangeViewpointSelectionCommand(
					session,
					callback,
					viewpoints,
					new HashSet<Viewpoint>(), 
					true, 
					monitor);
			TransactionalEditingDomain domain = session.getTransactionalEditingDomain();
			domain.getCommandStack().execute(command);

			EObject rootObject = session.getSemanticResources().iterator().next().getContents().get(0);

			/*
			 * Create representation
			 */
			Collection<RepresentationDescription> descriptions = 
					DialectManager.INSTANCE.getAvailableRepresentationDescriptions(session.getSelectedViewpoints(false),  
							rootObject );
			
			if(descriptions.isEmpty())
				throw new Exception("Could not found representation description for object: " + rootObject);
			
			// TODO: Select by name
			RepresentationDescription description = descriptions.iterator().next();

			DialectManager viewpointDialectManager = DialectManager.INSTANCE;
			Command createViewCommand = new CreateRepresentationCommand(
					session,
					description,
					rootObject,
					projectName, 
					monitor);
			 
			session.getTransactionalEditingDomain().getCommandStack().execute(createViewCommand);

			SessionManager.INSTANCE.notifyRepresentationCreated(session);
			
			/*
			 * Add pom.xml 
			 */
			if(groupID != null && artifactID != null) {
				
				// Note: this is just a demo to see if it's working
				IFile pomxml = project.getFile("pom.xml"); // init eclipse file
				File pomxmlfile = new File("pom.temp"); // prep file
				
				FileWriter fileWriter = new FileWriter(pomxmlfile);
				fileWriter.append(String.format(""
						+ "<groupID>%s</groupID>\n"
						+ "<artifactID>%s</artifactID>", 
						groupID, artifactID));
				fileWriter.close();
				
				pomxml.create(new FileInputStream(pomxmlfile), true, monitor); // create eclipse file with prep file's content
				pomxmlfile.delete(); // delete temp prep file
			}

			/*
			 * Open editor
			 */
			DRepresentation myDiagramRepresentation = viewpointDialectManager.getRepresentations(description, session).iterator().next();
			DialectUIManager dialectUIManager = DialectUIManager.INSTANCE;
				dialectUIManager.openEditor(
						session,
						myDiagramRepresentation,
						monitor);

			/*
			 * save session and refresh workspace
			 */
			session.save(monitor);
			project.refreshLocal(IResource.DEPTH_INFINITE, monitor);
			
		} catch (Exception e) {
			project.delete(true, null);
			project = null;
			throw e;
		}
	}	
}
