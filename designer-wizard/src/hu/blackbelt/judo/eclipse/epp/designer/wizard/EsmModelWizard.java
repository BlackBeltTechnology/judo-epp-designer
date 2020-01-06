package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.JudoProjectCreator.createProject;
import static org.eclipse.jface.dialogs.IMessageProvider.ERROR;

import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;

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
			if(createProject(pageOne.getProjectName(), pageOne.getTemplate(), pageOne.getModelTemplates())) {
				IWorkbench workbench = PlatformUI.getWorkbench();
				IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
				workbench.showPerspective("hu.blackbelt.judo.eclipse.epp.package.designer.wizard.judoperspective", window);
			}
		} catch (Exception e) {
			MessageBox msg = new MessageBox(this.getShell(), ERROR);
			msg.setMessage("An error occured while creating new judo project: " + e.getMessage());
			msg.open();
		}
		return true;
	}
	
}
