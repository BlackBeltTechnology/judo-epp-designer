package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.jface.dialogs.IMessageProvider.ERROR;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException;

public class EsmModelWizard extends Wizard implements INewWizard {
	protected EsmModelWizardPageOne pageOne;

	public EsmModelWizard() {
		super();
		setNeedsProgressMonitor(true);
	}

	@Override
	public void init(IWorkbench workbench, IStructuredSelection selection) {
	}

	@Override
	public String getWindowTitle() {
		return "Creating new Judo project";
	}

	@Override
	public void addPages() {
		pageOne = new EsmModelWizardPageOne();
		addPage(pageOne);
	}
	
	@SuppressWarnings("restriction")
	@Override
	public boolean performFinish() {
			final String projectName = pageOne.getProjectName();
			final Model selectedModel = pageOne.getSelectedModel();
			final IWizardContainer container = getContainer();
			final Boolean demoAccessPoint = pageOne.getAccessPoint();
			final String groupID = pageOne.getGroupdID();
			final String artifactID = pageOne.getArtifactID();

			try {
				getContainer().run(true, true, new IRunnableWithProgress() {
					public void run(IProgressMonitor monitor) {
				    	  try {
				    		  JudoProjectCreator jpc = new JudoProjectCreator();
				    		  jpc.createProject(
				    				  container, 
				    				  projectName,
				    				  selectedModel,
				    				  demoAccessPoint,
				    				  groupID,
				    				  artifactID,
				    				  monitor);
				    	  } catch (Exception e) {
							Activator.log.error(e, "Error on project create (creator): ");
							MessageBox msg = new MessageBox(getShell(), ERROR);
							
							if (e instanceof CoreException) {
								msg.setMessage("An error occured while creating new judo project: " + e.getMessage());
							} else if (e instanceof FileNotFoundException) {
								msg.setMessage("Unable to find selected model");
							} else if (e instanceof IOException) {
								msg.setMessage("Unable to create file to save model: " + e.getMessage());
							} else if (e instanceof EsmValidationException) {
								msg.setMessage("Unable to validate model: " + e.getMessage());
							} else {
								msg.setMessage("Unknown exception: " + e.getMessage());
							}
							
							msg.open();
						}
				      }
				   });
			} catch (InvocationTargetException | InterruptedException e) {
				Activator.log.error(e, "Error on project create: ");
				MessageBox msg = new MessageBox(getShell(), ERROR);
				msg.setMessage("Get exception: " + e.getMessage());
				msg.open();
			}
			
		return true;
	}
	
}
