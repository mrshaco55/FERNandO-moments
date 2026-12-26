FernandO Moments - What Does It Do?

FernandO Moments is a server memory and celebration plugin written for Minecraft (Spigot/Paper 1.21). Its description is as follows:

"The living memory of the server. Captures, celebrates, and never lets moments be forgotten."

In short, it records the moments players spend on the server, celebrates important milestones, and keeps a timeline of these events.

🎯 Key Features
1. Moment Capture and Celebration (Moment System)

The following player moments are automatically recorded and celebrated:

First Join
Join milestones (at a specific number of joins)
Playtime milestones
Level milestones
First kill / kill streaks
First death
First diamond / first netherite ingot
Custom item collection counts (item milestones)
Advancement unlocks
Time capsule openings

Celebrations can include:

Title & Subtitle screen messages
Action bar messages
Sound effects
Fireworks
Server-wide broadcasts
Reward items and commands (configurable in moments.yml)
2. Timeline

With the /timeline command, players can view their past moments. They can see previous milestones, first kills, first obtained items, and more as a list.

3. Time Capsule

With the /capsule command, players can:

Create a time capsule by storing a message and items
Set a future date/time for the capsule to open
Retrieve their items with a celebration once the timer expires
4. Anniversary

When the anniversary of a player's first join on the server arrives:

A special broadcast is sent to the server
The player receives a title + sound + firework celebration
At set intervals (e.g., at a specific time every day), all players celebrating their anniversary that day are listed
5. Leaderboard

A server-wide leaderboard is maintained across the following categories:

Number of moments
Playtime
Number of joins
Highest kill streak
6. User Interface (GUI)

The plugin features 5 GUI menus:

Main Menu
Timeline GUI
Capsule GUI
Leaderboard GUI
Settings GUI (preferences for notifications, sounds, and broadcasts)
📜 Commands
Command	Description	Aliases
/moments	Opens the main menu	moment, anılar, an, hatıra
/timeline	Opens your personal timeline	cizelge, jurnal
/capsule	Opens the time capsule menu	kapsul
🔐 Permissions
moments.use - Basic commands (default: true)
moments.timeline - Timeline access (default: true)
moments.capsule - Time capsule access (default: true)
moments.settings - Modify personal settings (default: true)
moments.admin - Admin commands (default: op)
moments.notify - Celebration notifications (default: true)
moments.bypass - Exemption from celebrations (default: false)
🔧 Technical Details
Platform: Spigot API 1.21.1
Java Version: 21
Dependencies: PlaceholderAPI (soft depend, optional)
Data Storage: Player profiles and capsules are saved on disk and recorded asynchronously in the background
Configuration Files: config.yml, messages.yml, moments.yml

In summary, this plugin acts like a "memory book" for a Minecraft server: it records and celebrates players' key moments, adds meaning to the gameplay experience through the time capsule and anniversary systems, and introduces a competitive layer with leaderboards.
