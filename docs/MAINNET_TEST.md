> **2.3.0 release-signed update (2026-12-02):** see
> [`RELEASE_2.3.0.md`](RELEASE_2.3.0.md). The release APK was installed on clean
> data, all six wallets were restored from seed, and a release-signed mainnet
> round trip succeeded. AVAX C-Chain and SOL are added with on-device signing;
> their live sends are pending a funded test amount.

# CoCo Wallet — Mainnet Test

**Date:** 2026-12-02
**App tested:** CoCo Wallet **2.2.0** (versionCode 9)
**Test device:** `emulator-5554`, `sdk_gphone64_x86_64`, Android 17 (API 37)
**APK SHA256 (tested):** `cc89fe4a0b881d8911b666897c2585cb31c9e2114e0ad5cef7dfc0ba7e6498ca`

v2.2.0 is based on v2.1.2 and adds the exact amount formatter, tx-hash
receipts, balance/fee preflight, duplicate-import cleanup, and diagnostics for
the last tx hash/block. It was installed over v2.0.2 with the same debug
signing certificate; existing wallets were preserved and duplicate entries were
removed on first launch.

## Test wallets

| Label | Address | Starting balance | Final balance |
|---|---|---:|---:|
| `Wallet 4041` / A | `5GcK67wByDECpQND6DfB6LyXNmQ3fakJQsRKLw8SLfLFMoYb` | 11.19867552856 | 11.307485799954 |
| `Stress Restored` / C | `5FndypEQRjJsoNbH1qzcZvHKLxcLVyLaJBhVAEQ6AELCsaSU` | 3.000000000000 | 2.898702114248 |
| `Final Restored` | `5FhNPTcVgcLtULJesgPLTmW3x7dgvcUNve8VU3p5GomQdhjQ` | 0.000000000000 | 0.089783685708 |
| `Wallet 8862` / B | `5FSYWCj2h1BjC3R3LX2qHsS8EM3mwGnMEsV1zbTsXLnRtLja` | 0.499891842854 | 0.499891842854 |
| `Live Account Test` | `5DFJF7tY4bpbpcKPJcBTQaKuCDEPCpiz8TRjpmLeTtweqmXL` | 1.899783685684 | 1.899783685684 |
| `Whole 1` | `5ED9KnY4PMhvDa7Pg41mW3HaLfyN2WgyoUhtQ6vSgC99ELkT` | 0.000891842854 | 0.000891842854 |
| 204 hot wallet (funder) | `5EZV81eQca94RspnWTQ4zpakpv2UrwLPZ7oUZXyRwUuSLNd6` | 104052.021257002167 | 104048.821040687868 |

Funding used a hot wallet on the test build host (seed supplied through
local environment configuration, sr25519). No treasury, sudo, validator, or
`setCode` operation was used.

## Create / load / fund

- **Create:** `Stress 220` was created on-device; the seed was shown once and
  the derived address was `5FndypEQRjJsoNbH1qzcZvHKLxcLVyLaJBhVAEQ6AELCsaSU`.
- **Fund:** 3.0 COCO was sent from the 204 hot wallet:
  - tx `0xce8b21e9f066f9faf538437e83420f453fca62c209866c2375d1f9c9f3192c81`
  - block hash `0x4aeb753a7fb3e49eac3c91a5e29bced611ae358bd8555676c431021f170d99ff`
  - the app displayed **`3.000000 COCO`** (the v2.0.2 whole-number bug was
    reproduced separately as `0.000000` before this build).
- **Load:** `Stress 220` was deleted and restored from its 12-word seed as
  `Stress Restored`; the address and balance were identical.
  `Final 220` was deleted and restored from its 12-word seed as
  `Final Restored`; address `5FhNPTcVgcLtULJesgPLTmW3x7dgvcUNve8VU3p5GomQdhjQ`
  and balance `0.099891842854` were identical.
- **Import dedupe:** importing the same mnemonic again returned
  `Already imported — switched to Stress Restored`; no duplicate wallet was
  added. Importing the raw 32-byte Ed25519 seed resolved to the same wallet.
  The duplicate entries from v2.0.2 (`Restored A`, `Raw A`) were removed on
  upgrade.
- **Persistence:** force-stop/relaunch preserved the active wallet, address,
  label, and balance.
- **Receive:** the QR dialog showed the active address and a QR image; the
  address matched the on-chain account.
- **Invalid recipient:** `5InvalidAddress123` was rejected locally; balance and
  nonce were unchanged.
- **Insufficient funds preflight:** sending 1000 COCO from a 2.899891 COCO
  wallet was rejected with:
  `Insufficient balance for amount + network fee. Keep at least 0.001000 COCO for fees.`
  No extrinsic was submitted, no fee was charged, and the nonce stayed at 1.

## Send / receive stress test

The wallet performed **25 successful mainnet transfers**:

- 1 initial 0.1 COCO send from `Stress 220` to A.
- 11 complete round-trip cycles of 0.05 COCO (22 sends) between
  `Stress Restored` and A.
- 1 send of 0.1 COCO from `Final 220` to A.
- 1 send of 0.01 COCO from `Final Restored` to A.

Every send returned an included receipt; every recipient balance increased.
The 11-cycle stress run started at A `11.19867552856` / C `2.899891842854`
and ended at A `11.197485799954` / C `2.898702114248` before the final two
test sends; the difference is entirely network fees. Twenty-two stress sends
were recorded with UI and API balances; no send was dropped, duplicated, or
attributed to the wrong nonce.

Representative included transactions:

| Purpose | Tx hash | Block |
|---|---|---:|
| Stress 220 → A, 0.1 COCO | `0xbcb534684cb1f6726f6aec275457fd7ff40db24cfe6ed4454461fdb09a77cead` | 3019531 |
| A → C, 0.05 COCO | `0xccbd698f5f915f165db6ffc0033d7b735c909461fa2d829369490c9948da451e` | 3020076 |
| C → A, 0.05 COCO | `0xcb0a74c7ccf6f5abd86450562243a796f79da2fc352b81d75b44282adba0bdeb` | 3020096 |
| A → C, 0.05 COCO | `0x8a1b000e567e7c4a61ccf8d81c09a1c10f51cfe5224375e3e2da1dcf83e609c7` | 3020116 |
| C → A, 0.05 COCO | `0x11dd8921161332bac08a4df320408369736c5d0f5355128a068bb0ad206dcbac` | 3020137 |
| A → C, 0.05 COCO | `0x359f9be69f91025c87339f13418db05e99055294779555e7f21df8feb18717ce` | 3020158 |
| Final 220 → A, 0.1 COCO | `0x0c005d77e8398933f69168184e52f0437a6977de3a15ea8501bcc2ee7bc0fe8f` | 3020221 |
| Final Restored → A, 0.01 COCO | `0xe24eea0b0858713b235f50d784a07102a8ab4eb8218f6c9e9666eb9ccf3fc15d` | 3020294 |

The app’s diagnostics after the final send:

```text
App: 2.2.0
Server: https://cocoio.cc
Address: 5FhNPTcVgcLtULJesgPLTmW3x7dgvcUNve8VU3p5GomQdhjQ
COCO balance: 0.089783
Last send: Included: 0xe24eea0b…3fc15d @ block 3020294
Last tx: 0xe24eea0b0858713b235f50d784a07102a8ab4eb8218f6c9e9666eb9ccf3fc15d
Last tx block: 3020294
Last error: none
```

This confirms the UI now shows the **extrinsic hash and block number** rather
than the block hash.

## Upgrade / regression checks

- Installed over v2.0.2 without uninstalling; the debug certificate matched.
- On upgrade, all v2.0.2 wallets were preserved; the two duplicate entries for
  A (`Restored A`, `Raw A`) were removed.
- Coin tabs: COCO, BTC, ETH, SOL, USDC, USDT all remained readable; COCO was
  exercised on mainnet.
- Unit tests: **38 tests, 0 failures, 10 skipped** (opt-in live tests).
- New `AmountsTest` covers whole-number and fractional formatting, exact
  base-unit parsing, and invalid input rejection.

## Gateway note

The tested build defaults to the beta gateway `https://cocoio.cc`. The
production gateway `https://companycoin.org` was also reachable during this
test. Both proxy the same CoCo Mainnet chain.

## BTC / ETH / SOL

BTC, ETH, and SOL sending are implemented and covered by offline vector tests
and a Solana devnet simulation, but have not been mainnet-tested. They are
marked **coming soon** in the release announcement.

## APK

`ANDROID/coco-wallet-2.2.0-debug.apk`

SHA-256:

```text
cc89fe4a0b881d8911b666897c2585cb31c9e2114e0ad5cef7dfc0ba7e6498ca
```
