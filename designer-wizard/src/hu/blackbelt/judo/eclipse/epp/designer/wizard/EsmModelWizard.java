package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.jface.dialogs.IMessageProvider.ERROR;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.sirius.ui.tools.api.project.ModelingProjectManager;
import org.eclipse.sirius.viewpoint.provider.SiriusEditPlugin;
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

	
    /**
     * Creates the project, all the directories and files and open the .odesign.
     *
     * @return true if successful
     */
	/*
    @Override
    public boolean performFinish() {
        boolean finished = true;
        try {
            final String projectName = newProjectPage.getProjectName();
            final IPath locationPath = newProjectPage.getLocationPath();
            getContainer().run(true, false, new IRunnableWithProgress() {

                @Override
                public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
                    try {
                        ModelingProjectManager.INSTANCE.createNewModelingProject(projectName, locationPath, true, monitor);
                    } catch (final CoreException e) {
                        throw new InvocationTargetException(e);
                    }
                }
            });
        } catch (InvocationTargetException e) {
            final IStatus status = new Status(IStatus.ERROR, SiriusEditPlugin.ID, IStatus.ERROR, e.getMessage(), e);
            SiriusEditPlugin.getPlugin().getLog().log(status);
            finished = false;
        } catch (InterruptedException e) {
            final IStatus status = new Status(IStatus.ERROR, SiriusEditPlugin.ID, IStatus.ERROR, e.getMessage(), e);
            SiriusEditPlugin.getPlugin().getLog().log(status);
            finished = false;
        }
        return finished;
    } */

	
	@Override
	public boolean performFinish() {
			String projectName = pageOne.getProjectName();
			Model selecredModel = pageOne.getSelectedModel();
			IWizardContainer container = getContainer();
		
			try {
				getContainer().run(true, true, new IRunnableWithProgress() {
				      public void run(IProgressMonitor monitor) {

				    	  try {
				    		  JudoProjectCreator jpc = new JudoProjectCreator();
				    		  jpc.createProject(container, projectName, selecredModel, monitor);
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
			/*IWorkbench workbench = PlatformUI.getWorkbench();
			IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
			workbench.showPerspective("hu.blackbelt.judo.eclipse.epp.package.designer.wizard.judoperspective", window);*/
		return true;
	}
	
}
