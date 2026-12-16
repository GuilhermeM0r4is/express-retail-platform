package erp.app.main;

import erp.app.exception.FileOpenFailedException;
import erp.core.ErpManager;
import erp.core.exception.UnavailableFileException;
import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import java.io.IOException;
import erp.core.exception.MissingFileAssociationException;

/**
 * Replaces the current state of the application with the state previously saved to a
 * file. Asks for the file name.
 */
class DoOpenFile extends Command<ErpManager> {

    DoOpenFile(ErpManager receiver) {
        super(Label.OPEN_FILE, receiver);
        addStringField("filename", Prompt.openFile());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            if (_receiver.isModified() && Form.confirm(Prompt.saveBeforeExit())) {
                try {
                    _receiver.save();
                } catch (MissingFileAssociationException e) {
                    String saveFilename = Form.requestString(Prompt.newSaveAs());
                    _receiver.saveAs(saveFilename);
                }
            }
            String filename = Form.requestString(Prompt.openFile());
            _receiver.load(filename);
        } catch (UnavailableFileException | IOException | MissingFileAssociationException e) {
            throw new FileOpenFailedException(e);
        }
    }
}
