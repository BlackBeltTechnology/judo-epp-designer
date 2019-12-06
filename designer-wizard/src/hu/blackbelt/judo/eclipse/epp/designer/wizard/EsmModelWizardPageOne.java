package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;

import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.IWorkspaceRoot;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Text;

/**
 * First (and currently the only) page in the Esm Model Wizard for Judo projects
 */
public class EsmModelWizardPageOne extends WizardPage {
	public static final IWorkspace workspace = getWorkspace();
    public static final IWorkspaceRoot root = workspace.getRoot();
    public static final String WORKSPACE_STR = root.getLocation().toString();
    
    public static final String DEFAULT_TEMPLATE_NAME = "New empty project";
	
    private Composite container;
    private Text projectNameText;
    private Combo dropDownMenu;
    
    public EsmModelWizardPageOne() {
        super("Create new Judo project");
        setTitle("Create new Judo project");
        setDescription("Name the new Judo project and select a template or create a new one.");
    }

    @Override
    public void createControl(Composite parent) {
        container = new Composite(parent, SWT.NONE);
        
        GridLayout layout = new GridLayout(2, false);
        GridData gd = new GridData(GridData.FILL_HORIZONTAL);
        container.setLayout(layout);

        //-----------------------------------------//
        //       Project name label and text       //
        //_________________________________________//
        Label projectNameLabel = new Label(container, SWT.NONE);
        projectNameLabel.setText("Project name: ");

        projectNameText = new Text(container, SWT.BORDER | SWT.SINGLE);
        projectNameText.setText("Judo_Default_Project");
        projectNameText.selectAll();
        projectNameText.setFocus();
        projectNameText.setToolTipText("Name's length must be at least 1 character and can contain: "
        		+ "\n- English letters (a-z, A-Z)"
        		+ "\n- digits (0-9) (but cannot start with digit)"
        		+ "\n- underscore (_) (only one between any two character).");
        
        projectNameText.addKeyListener(new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) {}
            
            @Override
            public void keyReleased(KeyEvent e) {
            	final String projectName = projectNameText.getText();
            	boolean goodToGo;
                if(goodToGo = !projectName.isEmpty()) {
                	
        	        final File isDirectoryExists = new File(WORKSPACE_STR, projectName);
					
					if(!(goodToGo = projectName.matches("^[a-zA-Z](_?[0-9a-zA-Z])*$"))) {
						setErrorMessage("Name's length must be at least 1 character and can contain: "
				        		+ "\n- English letters (a-z, A-Z)"
				        		+ "\n- digits (0-9) (but cannot start with digit)"
				        		+ "\n- underscore (_) (only one between any two character).");
					} else if(!(goodToGo = !(isDirectoryExists.exists() && isDirectoryExists.isDirectory()))) {
						setErrorMessage("Project " + projectName + " already exists.");
                    } else {
                    	setErrorMessage(null);
                    }
                } else {
                	setErrorMessage("Project name can't be empty");
                }
                setPageComplete(goodToGo);
            }
        });
        
        projectNameText.setLayoutData(gd);
        
        //----------------------------------------//
        //      Drop down menu and its label      //
        //________________________________________//
        Label dropDownMenuLabel = new Label(container, SWT.None);
        dropDownMenu = new Combo(container, SWT.DROP_DOWN);
        dropDownMenu.setLayoutData(gd);
        
        dropDownMenuLabel.setText("Project template: ");
        dropDownMenu.add(DEFAULT_TEMPLATE_NAME);
        dropDownMenu.setText(DEFAULT_TEMPLATE_NAME);
        /*
         * TODO need auto refresh in case the user changes directory after canceling the wizard
         *     or not if it's already refreshing itself automatically.
         */
        collectTemplates(parent);

        
        // required to avoid an error in the systems
        setControl(container);
        setPageComplete(true);
    }
    
    
    
    //////////////////////////
    //    HELPER METHODS    //
    //////////////////////////
    
    /**
     * Returns the name of the file that was selected as a template or null if new template selected
     * @return Template's name or null
     */
    public String getTemplate() {
    	return dropDownMenu.getText();
    }
    
    /**
     * Returns the name of the new project.
     * @return Project's name
     */
    public String getProjectName() {
    	return projectNameText.getText();
    }

    /**
     * Helper method to collect all the templates in the workspace directory.
     */
    private void collectTemplates(Composite parent) {
		try {
			for (File file : new File(WORKSPACE_STR).listFiles()) {
				// TODO maybe some rules to check if it's a valid file
				if(file.getName().matches("^[a-zA-Z](_?[0-9a-zA-Z])*$")) {
					dropDownMenu.add(file.getName());
				}
			}
		} catch (Exception e) {
			MessageBox msg = new MessageBox(parent.getShell(), ERROR);
			msg.setMessage("An error occured during collecting templates in the workspace directory: "
					+ WORKSPACE_STR.toString());
			msg.open();
		}
	}
    
    // ONLY FOR TESTING PORPOSES 'CUS ECLIPSE IS ******* SLOW
    //public static void main(String[] args) {}
    
}