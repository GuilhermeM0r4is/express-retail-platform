package erp.app.client;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.client.Prompt;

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
            for (Notification notification: _receiver.showClientNotifications(email)) {
                _display.addLine(notification.toString());
            }
            _display.display();
        } catch (UnknownClientException e) {
            throw new UnknownClientKeyException(email);
        }
    }
}
