package id.co.itasoft.dira.traillsupply.plugin.aw.webservice;

import org.joget.apps.app.service.AppUtil;
import org.joget.commons.util.LogUtil;
import org.joget.plugin.base.DefaultApplicationPlugin;
import org.joget.plugin.base.PluginWebSupport;
import org.json.JSONObject;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;
import javax.sql.DataSource;

public class TriggerDeleteItem extends DefaultApplicationPlugin implements PluginWebSupport {

    @Override
    public String getName() {
        return "Trigger Delete Item Restore Stock";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String getDescription() {
        return "Restore stock when delete row clicked";
    }

    @Override
    public String getLabel() {
        return "Trigger Delete Item";
    }

    @Override
    public String getClassName() {
        return getClass().getName();
    }

    @Override
    public String getPropertyOptions() {
        return "{}";
    }

    @Override
    public Object execute(Map properties) {
        return null;
    }

    // METHOD UTAMA WEB SERVICE
    @Override
    public void webService(HttpServletRequest request, HttpServletResponse response) {

        String idProduk = request.getParameter("id");
        JSONObject json = new JSONObject();

        try {
            DataSource ds = AppUtil.getApplicationContext().getBean("setupDataSource", DataSource.class);
            try (Connection con = ds.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE app_fd_produk SET stok = stok + 1 WHERE id = ?")) {

                ps.setString(1, idProduk);
                ps.executeUpdate();

                json.put("status", "success");
                json.put("message", "Stock restored");
            }

        } catch (SQLException e) {
            LogUtil.error(getClass().getName(), e, "Restore Stock Error");
            json.put("status", "error");
            json.put("message", e.getMessage());
        }

        try {
            response.setContentType("application/json");
            PrintWriter out = response.getWriter();
            out.print(json.toString());
            out.flush();
        } catch (Exception e) {
            LogUtil.error(getClass().getName(), e, "Write response error");
        }
    }
}
