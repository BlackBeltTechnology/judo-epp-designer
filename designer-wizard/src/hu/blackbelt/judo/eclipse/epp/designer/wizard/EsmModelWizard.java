package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.jface.dialogs.IMessageProvider.ERROR;

import java.io.FileNotFoundException;
import java.io.IOException;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;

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

	@Override
	public boolean performFinish() {
		try {
			JudoProjectCreator jpc = new JudoProjectCreator();
			jpc.createProject(this.getContainer(), pageOne.getProjectName(), pageOne.getTemplate(), pageOne.getModelTemplates());
			/*IWorkbench workbench = PlatformUI.getWorkbench();
			IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
			workbench.showPerspective("hu.blackbelt.judo.eclipse.epp.package.designer.wizard.judoperspective", window);*/
		} catch (Exception e) {

			MessageBox msg = new MessageBox(this.getShell(), ERROR);
			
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
		return true;
	}
	
}
