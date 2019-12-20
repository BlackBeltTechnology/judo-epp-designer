package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Text;

public class EsmModelWizardPageOne extends WizardPage {
    public static final String WORKSPACE_ROOT_LOCATION_STRING = getWorkspace().getRoot().getLocation().toString();
    public static final String REGEX = "^[a-zA-Z](_?[0-9a-zA-Z])*$";
    public static final String REGEX_DESCRIPTION = 
    		"Name's length must be at least 1 character and can contain: "
    		+ "English letters (a-z, A-Z)"
    		+ ", digits (0-9) (but cannot start with digit)"
    		+ ", underscore (_) (only one between any two character).";
    
    public static final String DEFAULT_TEMPLATE = "New empty project";
    public static final String DEFAULT_PROJECT_NAME = "Judo_Default_Project";
	
    private Composite container;
    private Text projectNameText;
    private Combo dropDownMenu;
    
    private ArrayList<IFile> modelTemplates;
    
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
        
        

        /*				 |--------------------|
         * Project name: | projectName        |
         *				 |--------------------|
         */
        Label projectNameLabel = new Label(container, SWT.NONE);
        projectNameLabel.setText("Project name: ");

        projectNameText = new Text(container, SWT.BORDER | SWT.SINGLE);
        projectNameText.setText(generateDefaultName());
        projectNameText.selectAll();
        projectNameText.setFocus();
        projectNameText.setToolTipText(REGEX_DESCRIPTION);
        
        projectNameText.addKeyListener(new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) {}
            
            @Override
            public void keyReleased(KeyEvent e) {
            	if(projectNameCheck(projectNameText.getText())) {
            		projectNameText.setForeground(null);
            	} else {
            		projectNameText.setForeground(new Color(Display.getCurrent(), 255,0,0));
            	}
            }
        });
        
        projectNameText.setLayoutData(gd);
        
        
        
        /*					 |---------------------------------------|
         * Project template: | /projectName/model/projectName.model  |
         *					 |---------------------------------------|
         */
        Label dropDownMenuLabel = new Label(container, SWT.None);
        dropDownMenu = new Combo(container, SWT.DROP_DOWN);
        dropDownMenu.setLayoutData(gd);
        
        dropDownMenuLabel.setText("Project template: ");
        dropDownMenu.add(DEFAULT_TEMPLATE);
        dropDownMenu.setText(DEFAULT_TEMPLATE);
        collectTemplates(parent);
        
        setControl(container);
        setPageComplete(true);
    }
    
    public String getTemplate() {
    	return dropDownMenu.getText();
    }

    public String getProjectName() {
    	return projectNameText.getText();
    }
    
    public ArrayList<IFile> getModelTemplates() {
    	return modelTemplates;
    }
    
    //////////////////////////
    //    HELPER METHODS    //
    //////////////////////////

    /*
	 * workspace/
     * |---project/
     *     |---model/
     *         |---diagram.aird
     *         |---model.model (-> template)
     */
    private void collectTemplates(Composite parent) {
    	modelTemplates = new ArrayList<IFile>();
    	modelTemplates.clear();
		try {
			for(IProject projects : getWorkspace().getRoot().getProjects()) {
				for(IResource resource : projects.getFolder("model").members()) {
					if(resource instanceof IFile) {
						IFile file = (IFile) resource;
						String name = file.getName();
						
						if(name.contains(".model") && name.split("\\.")[0].matches(REGEX)) {
							dropDownMenu.add(file.getFullPath().toString());
							modelTemplates.add(file);
						}
					}
				}
			}
		} catch (CoreException e) {
			MessageBox msg = new MessageBox(parent.getShell(), ERROR);
			msg.setMessage("An error occured during collecting templates in the workspace directory: " + e.getMessage());
			msg.open();
		}
	}
    
    private boolean projectNameCheck(final String name) {
    	boolean goodToGo;
        if(goodToGo = !name.isEmpty()) {
        	
        	// shall I not create file before checking name?
	        final File isDirectoryExists = new File(WORKSPACE_ROOT_LOCATION_STRING, name);
			
			if(!(goodToGo = name.matches(REGEX))) {
				setErrorMessage("Invalid project name");
			} else if(!(goodToGo = !(isDirectoryExists.exists() && isDirectoryExists.isDirectory()))) {
				setErrorMessage("Project " + name + " already exists.");
            } else {
            	setErrorMessage(null);
            }
			
        } else {
        	setErrorMessage("Project name can't be empty");
        }
        
        setPageComplete(goodToGo);
        return goodToGo;
    }
    
    private String generateDefaultName() {
    	int i = 0;
    	String toReturn = DEFAULT_PROJECT_NAME;
        while(!projectNameCheck(toReturn)) {
        	toReturn = DEFAULT_PROJECT_NAME + (++i);
        }
        return toReturn;
    }
    
    // ONLY FOR TESTING PORPOSES 'CUS ECLIPSE IS ******* SLOW
    //public static void main(String[] args) {}
    
}