package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IProjectDescription;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.SubProgressMonitor;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.sirius.business.api.componentization.ViewpointRegistry;
import org.eclipse.sirius.business.api.dialect.DialectManager;
import org.eclipse.sirius.business.api.dialect.command.CreateRepresentationCommand;
import org.eclipse.sirius.business.api.helper.SiriusResourceHelper;
import org.eclipse.sirius.business.api.modelingproject.ModelingProject;
import org.eclipse.sirius.business.api.query.DRepresentationQuery;
import org.eclipse.sirius.business.api.query.ViewpointQuery;
import org.eclipse.sirius.business.api.session.DefaultLocalSessionCreationOperation;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.business.api.session.ViewpointSelector;
import org.eclipse.sirius.tools.api.command.semantic.AddSemanticResourceCommand;
import org.eclipse.sirius.ui.business.api.dialect.DialectUIManager;
import org.eclipse.sirius.ui.business.api.session.EditingSessionEvent;
import org.eclipse.sirius.ui.business.api.session.IEditingSession;
import org.eclipse.sirius.ui.business.api.session.SessionUIManager;
import org.eclipse.sirius.ui.tools.api.project.ModelingProjectManager;
import org.eclipse.sirius.ui.tools.internal.viewpoint.ViewpointHelper;
import org.eclipse.sirius.viewpoint.DRepresentation;
import org.eclipse.sirius.viewpoint.DRepresentationDescriptor;
import org.eclipse.sirius.viewpoint.description.RepresentationDescription;
import org.eclipse.sirius.viewpoint.description.Viewpoint;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.PlatformUI;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.LoadArguments;

public class JudoProjectCreator {

	private IProject project;
	private IFolder modelFolder;
	private IFile modelFile;
	private Session representation;

	public void createProject(IWizardContainer wizardContainer, final String projectName, final Model templateModel, IProgressMonitor monitor) throws Exception {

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

			// TODO: Progressbar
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

			esmModel.addContent(newTemplateModel);
			esmModel.saveEsm();
			
			
			Session session = nature.getSession();
			/************************************/
			
			// Session session = nature.getSession();

	        //URI representationsURI = URI.createPlatformResourceURI(
	        //		project.getFullPath().append(ModelingProject.DEFAULT_REPRESENTATIONS_FILE_NAME).toString(), true);

			//DefaultLocalSessionCreationOperation o = new DefaultLocalSessionCreationOperation(representationsURI, monitor);
			//o.execute();
			//Session session = o.getCreatedSession();

//			session = SessionManager.INSTANCE.getSession(esmModel.getResource());
//			Resource res = session.getSemanticResources().iterator().next();
			
			final AddSemanticResourceCommand command = new AddSemanticResourceCommand(session, modelUri, monitor);
			session.getTransactionalEditingDomain().getCommandStack().execute(command);
			
			session.getTransactionalEditingDomain().getCommandStack().execute(
					  new RecordingCommand(session.getTransactionalEditingDomain()) {
					    @Override
					    protected void doExecute() {
					        getAvailableViewpointsForEsmModel().forEach(v -> new ViewpointSelector(session).selectViewpoint(v, true, monitor));        
							Collection<RepresentationDescription> descs = DialectManager.INSTANCE.getAvailableRepresentationDescriptions(session.getSelectedViewpoints(true), newTemplateModel);
					    	session.addSemanticResource(modelUri, monitor);
							
							for (RepresentationDescription desc : descs) {
								if (DialectManager.INSTANCE.canCreate(newTemplateModel, desc)) {
									DRepresentation rep = DialectManager.INSTANCE.createRepresentation("dfsdfsdfsdf", newTemplateModel, desc, session, monitor);
									DialectUIManager.INSTANCE.openEditor(session, rep, monitor);
									session.save(new NullProgressMonitor());
								}
							}

					    }
					  });
			
			// session = nature.getSession();
			
			/*
			o = new DefaultLocalSessionCreationOperation(representationsURI, monitor);
			o.execute();
			Session session2 = o.getCreatedSession();
			Resource res = session2.getSemanticResources().iterator().next();
			session2 = SessionManager.INSTANCE.getSession(res);
			
			
			final RepresentationDescription representationDescription = WizardUtils
					.getRepresentationDescription(newTemplateModel, session2, "diagramEntity");
						
	        // representation = DialectManager.INSTANCE.createRepresentation(this.name, root, this.description, session, monitor);
						
			DRepresentation representation = DialectManager.INSTANCE.createRepresentation("Default Entity Diagram", newTemplateModel,
					representationDescription, session2, monitor);

	        if (representation != null) {
	            new DRepresentationQuery(representation).getRepresentationDescriptor().setName("Default Entity Diagram");
	        }  */
			
			
			
			
			
			
			// Session resourceSession = SessionManager.INSTANCE.getSession(newTemplateModel);
			// WizardUtils.enableViewpoint(resourceSession, monitor);


			
			/*
			RecordingCommand createcommand = new RecordingCommand(session.getTransactionalEditingDomain()) {

				@Override
				protected void doExecute() {
					//DRepresentation representation = DialectManager.INSTANCE.createRepresentation("Default Entity Diagram", newTemplateModel,
					//		representationDescription, session, monitor);
					//IEditorPart part = DialectUIManager.INSTANCE.openEditor(session, representation, monitor);
					//part.doSave( monitor ); // #44: sometimes, Sirius editors are marked as dirty on the first opening
				}
			};
			try {
				session.getTransactionalEditingDomain().getCommandStack().execute(createcommand);
			} catch (Exception e) {
				Activator.getPlugin().log.error(e, "Error create representation");
			} */


			/*
            CreateRepresentationCommand createRepresentationCommand = new CreateRepresentationCommand(session, representationDescription, newTemplateModel, "Remelem jo lesz",
                    new SubProgressMonitor(monitor, 4));

            IEditingSession editingSession = SessionUIManager.INSTANCE.getUISession(session);
            editingSession.notify(EditingSessionEvent.REPRESENTATION_ABOUT_TO_BE_CREATED_BEFORE_OPENING);
            session.getTransactionalEditingDomain().getCommandStack().execute(createRepresentationCommand);
            editingSession.notify(EditingSessionEvent.REPRESENTATION_CREATED_BEFORE_OPENING);
//            createdDRepresentation = createRepresentationCommand.getCreatedRepresentation();
            monitor.worked(1);
			*/

            /*
            IRunnableWithProgress representationCreationRunnable = new IRunnableWithProgress() {

                @Override
                public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
                    try {
                        monitor.beginTask(org.eclipse.sirius.viewpoint.provider.Messages.CreateRepresentationAction_creationTask, 5);
                        CreateRepresentationCommand createRepresentationCommand = new CreateRepresentationCommand(session, representationDescription, newTemplateModel, "Remelem jo lesz",
                                new SubProgressMonitor(monitor, 4));

                        IEditingSession editingSession = SessionUIManager.INSTANCE.getUISession(session);
                        editingSession.notify(EditingSessionEvent.REPRESENTATION_ABOUT_TO_BE_CREATED_BEFORE_OPENING);
                        session.getTransactionalEditingDomain().getCommandStack().execute(createRepresentationCommand);
                        editingSession.notify(EditingSessionEvent.REPRESENTATION_CREATED_BEFORE_OPENING);
//                        createdDRepresentation = createRepresentationCommand.getCreatedRepresentation();
                        monitor.worked(1);
                    } finally {
                        monitor.done();
                    }
                }
            }*/
            //PlatformUI.getWorkbench().getProgressService().run(true, false, representationCreationRunnable);

			
			
//			SiriusResourceHelper.
			/************************************/
			
			
			
			
			/*
	        URI representationsURI = URI.createPlatformResourceURI(
	        		project.getFullPath().append(ModelingProject.DEFAULT_REPRESENTATIONS_FILE_NAME).toString(), true);
	        
	        
			Session session = SessionManager.INSTANCE.getSession(representationsURI, monitor);
			
			// session.addSemanticResource(esmModel.getResource().getURI(), monitor);
			session.getTransactionalEditingDomain().getCommandStack().execute(
					  new RecordingCommand(session.getTransactionalEditingDomain()) {
					    @Override
					    protected void doExecute() {
					    	session.addSemanticResource(modelUri, monitor);
					        // Enable viewpoints
					        getAvailableViewpointsForEsmModel().forEach(v -> new ViewpointSelector(session).selectViewpoint(v, true, monitor));        
					    }
					  });

//			new ViewpointSelector(session).selectViewpoint(viewpoint, createNewRepresentations, monitor);

	        // Search for entity diagram
    		Optional<RepresentationDescription> entityDiagram = getAvailableViewpointsForEsmModel()
    				.stream()
    				.flatMap(r -> r.getOwnedRepresentations().stream())
    				.filter(r -> "diagramEntity".equals(r.getName()))
    				.findFirst();
    		
    		if (entityDiagram.isPresent()) {
				DialectManager.INSTANCE.createRepresentation("Default Entity Diagram", newTemplateModel, entityDiagram.get(), session, monitor);			    			
    		} else {
    			Activator.log.error("Could not found 'diagramEntity'");
    		} */

			// DialectManager.INSTANCE.createRepresentation("Default Entity Diagram", newTemplateModel, getEntityDiagram(), session, monitor);				
	        
			// Refresh workspace
//			project.refreshLocal( IResource.DEPTH_INFINITE, monitor);

			
		} catch (Exception e) {
			// project.delete(true, null);
			// project = null;
			throw e;
		}
	}
	
    public static Collection<Viewpoint> getAvailableViewpointsForEsmModel() {
        ViewpointRegistry registry = ViewpointRegistry.getInstance();
        Set<Viewpoint> viewPoints = registry.getViewpoints()
        		.stream().filter(v -> new ViewpointQuery(v).handlesSemanticModelExtension("model"))
        		.collect(Collectors.toSet());
        return viewPoints;
    }

    
    public static RepresentationDescription getEntityDiagram() throws CoreException {
    	return getAvailableViewpointsForEsmModel().stream()
    		.flatMap(r -> r.getOwnedRepresentations().stream())
    		.filter(r -> "diagramEntity".equals(r.getName())).findFirst()
    		.orElseThrow(() -> 
    			new CoreException(new Status(Status.ERROR, Activator.getPlugin().getBundle().getSymbolicName(), "Validation error on default model")));
    	
    }

    /**
     * The current perspective must be modeling.
     */
    /*
    public static void openDiagram(final IProgressMonitor monitor, IProject project, final String diagramName,
    		final String diagramInstanceName, final EObject rootObject) {
    	// Init the representation
    	final Option<ModelingProject> optionalModelingProject = ModelingProject.asModelingProject(project);
    	if (optionalModelingProject.some()) {
    		final Session session = optionalModelingProject.get().getSession();

    		final RepresentationDescription representationDescription = WizardUtils
    				.getRepresentationDescription(rootObject, session, diagramName);

    		RecordingCommand createcommand = new RecordingCommand(session.getTransactionalEditingDomain()) {

    			@Override
    			protected void doExecute() {
    				DRepresentation representation = DialectManager.INSTANCE.createRepresentation(diagramInstanceName,
    						rootObject, representationDescription, session, monitor);
    				DialectUIManager.INSTANCE.openEditor(session, representation, monitor);
    			}
    		};
    		try {
    			session.getTransactionalEditingDomain().getCommandStack().execute(createcommand);
    		} catch (Exception e) {
    			Activator.getDefault().getLog().log(new Status(IStatus.ERROR, Activator.PLUGIN_ID,
    					Messages.NewExtensionWizard_RepresentationCreationError, e));
    		}
    	}
    } */
}
