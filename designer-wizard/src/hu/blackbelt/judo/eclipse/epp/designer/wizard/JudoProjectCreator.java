package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.DEFAULT_TEMPLATE;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static java.util.UUID.randomUUID;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.util.URI;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException;

public abstract class JudoProjectCreator {

	private static IProject project;
	private static IFolder modelFolder;
	private static IFile modelFile;
	private static IFile airdFile;

	/*
	 * workspace/
	 * |---project/
	 *     |---model/
	 *         |---diagram.aird
	 *         |---model.model
	 * |---project1/
	 *     |---model1/
	 *         |---diagram1.aird
	 *         |---model1.model
	 * ...
	 */

	public static boolean createProject(final String projectName, final String template, final ArrayList<IFile> modelTemplates)
			throws Exception {
		
		/*
		 * Create project
		 */
		try {
			project = getWorkspace().getRoot().getProject(projectName);
			project.create(new NullProgressMonitor());
			project.open(null);


			/*
			 * Create folders: /model
			 */
			modelFolder = project.getFolder("model");
			modelFolder.create(true, true, null);

			
			/*
			 * Create file: projectName.model
			 */
			modelFile = modelFolder.getFile(projectName + ".model");
			if (template.equals(DEFAULT_TEMPLATE)) {

				// create model
				File out = new File(projectName + randomUUID().toString() + ".model");

				EsmModel esmModel = buildEsmModel()
						.uri(URI.createURI(out.toURI().toString()))
						.name(projectName)
						.build();

				esmModel.addContent(newModelBuilder()
						.withName(projectName)
						.build());
				
				esmModel.saveEsmModel();

				modelFile.create(new FileInputStream(out), true, null);
				out.delete();
			} else {
				// load model
				for (IFile currentModelFile : modelTemplates) {
					if (currentModelFile.getFullPath().toString().equals(template)) {
						modelFile.create(new FileInputStream(currentModelFile.getLocation().toFile()), true, null);
						break;
					}
				}
			}
			
			
			/*
			 * Create file: projectName.aird
			 */
			airdFile = modelFolder.getFile(projectName + ".aird");
			File temp = new File(projectName + randomUUID() + ".aird");
			FileWriter out = new FileWriter(temp);
			
			out.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
			out.append("<viewpoint:DAnalysis xmi:version=\"2.0\" xmlns:xmi=\"http://www.omg.org/XMI\" "
					+ "xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" "
					+ "xmlns:description=\"http://www.eclipse.org/sirius/description/1.1.0\" "
					+ "xmlns:viewpoint=\"http://www.eclipse.org/sirius/1.1.0\" "
					+ "xsi:schemaLocation=\"http://www.eclipse.org/sirius/description/1.1.0 "
					+ "http://www.eclipse.org/sirius/1.1.0#//description\" "
					+ "uid=\"" + randomUUID() + "\" "
					+ "selectedViews=\"" + randomUUID() + "\" version=\"14.1.0.201810161215\">");
			out.append("<semanticResources>Judo_Default_Project.model</semanticResources>");
			out.append("<ownedViews xmi:type=\"viewpoint:DView\" uid=\"" + randomUUID() + "\">");
			out.append("<viewpoint xmi:type=\"description:Viewpoint\" "
					+ "href=\"platform:/plugin/hu.blackbelt.judo.meta.esm.designer/description/esm.odesign#//@ownedViewpoints[name='viewpointModelling']\"/>");
			out.append("</ownedViews>");
			out.append("</viewpoint:DAnalysis>");
			out.append("");
			
			out.close();
			
			airdFile.create(new FileInputStream(temp), true, null);
			temp.delete();
			
			return true;
		} catch (IOException | CoreException | EsmValidationException e) {
			project = null;
			if (e instanceof CoreException) {
				throw new Exception("Unable to create new project: " + e.getMessage());
			} else if (e instanceof IOException) {
				throw new Exception("Unable to create temp model file: " + e.getMessage());
			} else if (e instanceof EsmValidationException) {
				throw new Exception("Unable to validate model: " + e.getMessage());
			}
			
			return false;
		}
	}
	
}
