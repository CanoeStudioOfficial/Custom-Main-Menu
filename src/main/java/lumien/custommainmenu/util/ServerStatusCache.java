package lumien.custommainmenu.util;

import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.ServerPinger;
import net.minecraft.util.text.translation.I18n;

public class ServerStatusCache
{
	private static final long PING_TIMEOUT_MS = 5000L;
	private static final long REFRESH_INTERVAL_MS = 30000L;
	private static final Pattern POPULATION_PATTERN = Pattern.compile("(\\d+)\\D+(\\d+)");
	private static final Map<String, Entry> ENTRIES = new HashMap<String, Entry>();

	private static class Entry
	{
		final ServerData data;
		final ServerPinger pinger;
		long lastAttempt;
		long attemptStarted;
		boolean finished;
		boolean online;
		int players = -1;
		int maxPlayers = -1;

		Entry(String ip)
		{
			this.data = new ServerData("", ip, false);
			this.pinger = new ServerPinger();
		}
	}

	public static String getStatus(String ip)
	{
		if (ip == null || ip.isEmpty())
		{
			return "";
		}

		long now = System.currentTimeMillis();
		Entry entry = ENTRIES.get(ip);

		if (entry == null)
		{
			entry = new Entry(ip);
			ENTRIES.put(ip, entry);
		}

		if (entry.lastAttempt == 0L)
		{
			startPing(entry, now);
		}
		else if (entry.finished && now - entry.lastAttempt >= REFRESH_INTERVAL_MS)
		{
			startPing(entry, now);
		}
		else if (!entry.finished && now - entry.attemptStarted > PING_TIMEOUT_MS)
		{
			entry.pinger.clearPendingNetworks();
			entry.finished = true;
			entry.online = false;
		}

		if (!entry.finished)
		{
			return I18n.translateToLocal("dwm.fm.tfch.server_status.pinging");
		}
		else if (entry.online)
		{
			String status = I18n.translateToLocal("dwm.fm.tfch.server_status.online");

			if (entry.maxPlayers > 0)
			{
				status = status + " " + entry.players + "/" + entry.maxPlayers;
			}

			return status;
		}
		else
		{
			return I18n.translateToLocal("dwm.fm.tfch.server_status.offline");
		}
	}

	private static void startPing(Entry entry, long now)
	{
		entry.lastAttempt = now;
		entry.attemptStarted = now;
		entry.finished = false;
		entry.online = false;
		entry.players = -1;
		entry.maxPlayers = -1;
		entry.data.pingToServer = -1L;
		entry.data.serverMOTD = "";
		entry.data.populationInfo = "";

		try
		{
			entry.pinger.ping(entry.data);
		}
		catch (UnknownHostException e)
		{
			entry.finished = true;
		}
		catch (Throwable t)
		{
			entry.finished = true;
		}
	}

	public static void tick()
	{
		if (ENTRIES.isEmpty())
		{
			return;
		}

		long now = System.currentTimeMillis();

		for (Entry entry : ENTRIES.values())
		{
			if (entry.finished)
			{
				continue;
			}

			try
			{
				entry.pinger.pingPendingNetworks();
			}
			catch (Throwable t)
			{
				entry.finished = true;
				entry.online = false;
				continue;
			}

			if (entry.data.pingToServer >= 0L)
			{
				entry.finished = true;
				entry.online = true;
				parsePopulation(entry);
			}
			else if (now - entry.attemptStarted > PING_TIMEOUT_MS)
			{
				entry.pinger.clearPendingNetworks();
				entry.finished = true;
				entry.online = false;
			}
		}
	}

	private static void parsePopulation(Entry entry)
	{
		if (entry.data.populationInfo == null)
		{
			return;
		}

		String clean = entry.data.populationInfo.replaceAll("\u00a7.", "");
		Matcher matcher = POPULATION_PATTERN.matcher(clean);

		if (matcher.find())
		{
			try
			{
				entry.players = Integer.parseInt(matcher.group(1));
				entry.maxPlayers = Integer.parseInt(matcher.group(2));
			}
			catch (NumberFormatException e)
			{
				// Ignore malformed population info
			}
		}
	}
}
