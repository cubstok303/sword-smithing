# Sword Smithing

Trade, Grand Exchange, and bar splitting helper for rune 2h sword smithing. Replaces a spreadsheet, showing results in an overlay while you type your prices into the sidebar.

## Features

- **Sword Stack:** Shows your sword price, noted swords in inventory, and their total value.
- **Trade:** Shows the partner's coins, your offered swords, max buy, and whether their offer is over, under, or even with your price. Reads the trade window automatically, or accepts typed values.
- **Grand Exchange:** Shows how many runite bars your coins can buy (in multiples of 3), the cost, leftover coins, and the bar price at which 3 more bars become affordable.
- **Bar Splitter:** Divides your runite bars across your smithing accounts in multiples of 3, with the remainder kept on main.
- **Overlay:** Bottom-right, semi-transparent, drawn above other windows, shown only when logged in. Each section can be toggled.

## Usage

1. Open the **Sword Smithing** sidebar panel.
2. Enter your sword price under **Sword Stack** and your bar price under **Grand Exchange**.
3. Under **Bar Splitter**, set your smithing account count and tick **Main smithing** if your main is smithing.
4. Open a trade. The **Trade** section fills in from the trade window. Use the **Override** box to type values instead.

The plugin only reads your inventory and trade window. It never clicks, accepts trades, or sends messages.

## Configuration

Settings are in the sidebar panel.

| Setting | Description |
|---|---|
| Sword price | Price you charge per sword |
| Bar price | Grand Exchange price of one runite bar |
| Threshold type | Absolute (gp) or percentage, for when Price for 3 More appears |
| Threshold | How close the bar price must be to show Price for 3 More |
| Smithing accounts | Number of accounts smithing, including main if ticked |
| Main smithing | Whether your main account is one of the smithing accounts |
| Trade override | Use typed buyer's coins and traded swords instead of the trade window |
| Bar override | Use a typed bar count instead of your inventory |
| Overlay sections | Show or hide Sword Stack, Trade, Grand Exchange, and Bar Splitter |

## Notes

- Only noted rune 2h swords are counted. Unnoted swords are ignored.
- The Bar Splitter holds its split while you trade bars out. It recalculates when bars reach 0, when the count rises, or on Reset.
- Trade values clear when the trade closes and on logout. Saved settings persist.
- The trade reader depends on the trade window layout, so a game update may require a plugin update.

## Building

```
./gradlew build
./gradlew run
```

Calculation tests: `./gradlew test`

## License

BSD 2-Clause. See [LICENSE](LICENSE).