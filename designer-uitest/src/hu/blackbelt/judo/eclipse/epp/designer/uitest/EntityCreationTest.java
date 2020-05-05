package hu.blackbelt.judo.eclipse.epp.designer.uitest;

import org.eclipse.swtbot.eclipse.finder.SWTWorkbenchBot;
import org.eclipse.swtbot.eclipse.finder.widgets.SWTBotView;
import org.eclipse.swtbot.eclipse.gef.finder.SWTGefBot;
import org.eclipse.swtbot.eclipse.gef.finder.widgets.SWTBotGefEditPart;
import org.eclipse.swtbot.eclipse.gef.finder.widgets.SWTBotGefEditor;
import org.eclipse.swtbot.swt.finder.SWTBot;
import org.eclipse.swtbot.swt.finder.junit.SWTBotJunit4ClassRunner;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotMenu;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(SWTBotJunit4ClassRunner.class)
public class EntityCreationTest {

	private static SWTGefBot bot;

	@BeforeClass
	public static void beforeClass() throws Exception {
		bot = new SWTGefBot();
	}

	@Test
	public void createSimpleModel() {
		bot.viewByTitle("Welcome").show();
		bot.viewByTitle("Welcome").close();
		bot.viewByTitle("Package Explorer").show();
		bot.perspectiveByLabel("Modeling").activate();
		bot.menu("File").menu("New").menu("Modeling Project").click();
		bot.sleep(5000);
		bot.textWithLabel("&Project name:").setText("test");
		bot.sleep(1000);
		bot.button("Finish").click();
		bot.sleep(500);
		bot.viewByTitle("Model Explorer").show();
		bot.tree().getTreeItem("test").contextMenu("New").menu("Other...").click();
		bot.sleep(500);
		bot.tree().getTreeItem("Other").expand().getNode("EMF Model").select();
		bot.sleep(500);
		bot.button("Next >").click();
		bot.sleep(500);
		bot.textWithLabel("&File name:").setText("TestModel.model");
		bot.sleep(500);
		bot.button("Browse...", 1).click();
		bot.sleep(500);
		bot.table().select("http://blackbelt.hu/judo/meta/esm");
		bot.sleep(500);
		bot.table().getTableItem("http://blackbelt.hu/judo/meta/esm").doubleClick();
		bot.sleep(500);
		bot.comboBox().setSelection("Model");
		bot.sleep(1000);
		bot.button("Finish").click();
		bot.sleep(1000);
		bot.viewByTitle("Model Explorer").show();
		bot.tree().getTreeItem("test").expand().getNode("TestModel.model").expand().getNode("Model").select();
		bot.tree().contextMenu("New Representation").menu("Other...").click();
		bot.tree().getTreeItem("Modelling").getNode("EntityType Diagram").select();
		bot.button("Finish").click();
		bot.button("OK").click();
		bot.editorByTitle("new EntityType Diagram").show();
		bot.viewByTitle("Properties").show();
		bot.styledText(1).setText("TestModel");
		bot.sleep(1000);
		bot.editorByTitle("new EntityType Diagram").show();
		SWTBotGefEditor editor = bot.gefEditor("new EntityType Diagram"); // editor must be already open
		editor.activateTool("Entity");
		editor.click(100, 100);
		bot.button("OK").click();
		// Simulate creation of element from palette
	}

	@AfterClass
	public static void sleep() {
		bot.sleep(2000);
	}
}
