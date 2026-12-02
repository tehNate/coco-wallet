# CoCo Wallet 2.2.0 — Test Report

**Date:** 2026-12-02
**App:** CoCo Wallet 2.2.0 (versionCode 9)
**APK SHA-256:** `cc89fe4a0b881d8911b666897c2585cb31c9e2114e0ad5cef7dfc0ba7e6498ca`
**Device:** `emulator-5554`, `sdk_gphone64_x86_64`, Android 17 / API 37
**Network:** CoCo Mainnet, gateway `https://cocoio.cc`
**Chain:** genesis `0xb5fa1bef946096bd2cf814d3a284702583b248f4db8d8d1e13dc027239dd0e2f`,
spec 111

## Result

**25 successful mainnet transfers**, including **11 complete 0.05 COCO
round-trip cycles (22 sends)**, plus create, fund, load, receive, persistence,
invalid-address, and insufficient-balance checks. Zero on-chain failures after
the 2.2.0 preflight was added.

## Test matrix

| # | Test | Result | Evidence |
|---|---|---|---|
| 1 | Upgrade 2.0.2 → 2.2.0 in place | PASS | Same debug certificate; wallets preserved |
| 2 | Duplicate cleanup on upgrade | PASS | `Restored A` + `Raw A` duplicates removed; A retained |
| 3 | Create new wallet | PASS | `Stress 220` / `Stress Restored`, C address `5Fndyp…` |
| 4 | Whole-number balance display | PASS | 3.0 COCO funded; UI showed `3.000000 COCO` |
| 5 | 12-word seed restore | PASS | Delete + reimport restored same address and balance |
| 6 | Raw Ed25519 seed restore | PASS | Same address, deduplicated to existing wallet |
| 7 | Duplicate import behavior | PASS | “Already imported — switched to …”; no new entry |
| 8 | Fund from 204 hot wallet | PASS | 3.0 COCO funding tx `0xce8b21e9…3192c81` |
| 9 | Receive / QR | PASS | QR dialog showed active address `5Fndyp…` |
| 10 | Invalid recipient | PASS | Rejected locally; no nonce/fee change |
| 11 | Insufficient-balance preflight | PASS | Friendly error; no extrinsic, no fee, nonce unchanged |
| 12 | Tx-hash receipt | PASS | `Last tx` / `@ block` shown; API matched |
| 13 | 1 round-trip cycle | PASS | 2 sends; balances moved in both directions |
| 14 | 10 more round-trip cycles | PASS | 20 sends; all included; no nonce gaps |
| 15 | Final 0.1 send from new wallet | PASS | Tx `0x0c005d77…7bc0fe8f`, block 3020221 |
| 16 | Restored-wallet spend | PASS | Tx `0xe24eea0b…f3fc15d`, block 3020294 |
| 17 | Force-stop / relaunch persistence | PASS | Active wallet, address, label, balance preserved |
| 18 | Unit tests | PASS | 38 tests, 0 failures, 10 opt-in live tests skipped |

## Stress-run accounting

- Start: A `11.19867552856`, C `2.899891842854`
- After 11 cycles: A `11.197485799954`, C `2.898702114248`
- The only decrease is mainnet transaction fees.
- A final 0.1 + 0.01 COCO receive brought A to
  `11.307485799954`; the final restored wallet held `0.089783685708`.

## Fixes verified

1. **Exact amount formatting** via `Amounts` (`BigDecimal`), including
   `1.000000` / `3.000000` for whole-number balances.
2. **Tx hash + block number** in the send toast and diagnostics.
3. **Balance/fee preflight** with a 0.001 COCO reserve.
4. **Duplicate import prevention** and startup duplicate cleanup.

## Residual limitations

- BTC/ETH/SOL sends remain implemented but not mainnet-tested.
- The build is debug-signed; release signing requires the operator’s keystore.
- The 204 node still runs with `--rpc-methods=unsafe`; UFW blocks 9944
  externally. Removing those flags requires a separate maintenance action.
- The mainnet node’s default state pruning limits historical event queries to
  roughly the last 256 blocks. This does not affect current wallet sends.
