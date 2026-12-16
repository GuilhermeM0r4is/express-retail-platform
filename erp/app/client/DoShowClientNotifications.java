package erp.app.client;

import erp.app.exception.UnknownClientKeyException;
import erp.core.ErpManager;
import erp.core.exception.UnknownClientException;
import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows a client's pending notifications. Asks for the client's identifier and then
 * presents the notifications received by the client through the default notification
 * mechanism.
 */
class DoShowClientNotifications extends Command<ErpManager> {

    DoShowClientNotifications(ErpManager receiver) {
        super(Label.SHOW_CLIENT_NOTIFICATIONS, receiver);
    }

    @Override
    protected final void execute() throws CommandException {
        String email = Form.requestString(Prompt.clientId());
        try {
            // only works if client does have notifications to show
            for (String line: _receiver.showClientNotifications(email)) {
                _display.addLine(line);
            }
            _display.display();
        } catch (UnknownClientException e) {
            throw new UnknownClientKeyException(email);
        }
    }
}
