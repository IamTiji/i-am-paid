# I am Paid

A simple Fabric Minecraft mod to play with paid and unpaid accounts together. Requires Fabric API and Minecraft 26.3.

### Commands:
`/iampaid`: Players who run this will rejoin the server as paid players. If they fail to authenticate, this mod will automatically revert them back to unpaid account.

`/serverip`: Guess the server IP from its callers' context. This is used to make player rejoin in above command. 

`/serverip [<new_ip>]`: Only OPs (Permission level 4) can run this, it will override the guessed IP address to IP specified in `new_ip`. Setting this to null will clear out the override.