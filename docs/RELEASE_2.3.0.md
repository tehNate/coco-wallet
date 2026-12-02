# CoCo Wallet 2.3.0 — Release-Signed Test Report

**Date:** 2026-12-02  
**App:** CoCo Wallet **2.3.0** (versionCode 10)  
**Release APK SHA-256:** `e626270217c21e533a4d2ebb3c2d17bfbec72762631ba9ffcb7e15d52f6d526f`  
**Debug APK SHA-256:** `579db9f1019315a11167a22724250183f262c0a2ccb663ac8993d6e462c44908`  
**Signing certificate SHA-256:** `C5:8B:BD:32:A6:F5:F3:D5:18:F7:3C:8C:23:D4:B4:00:FC:9F:F0:7D:94:BC:95:FF:64:DC:A9:81:6D:3C:90:D1`  
**Device:** `emulator-5554`, `sdk_gphone64_x86_64`, Android 17 / API 37  
**Network:** CoCo Mainnet, gateway `https://cocoio.cc`  
**Chain:** genesis `0xb5fa1bef946096bd2cf814d3a284702583b248f4db8d8d1e13dc027239dd0e2f`, spec 111

## Release-signed install

The debug build was uninstalled and the **release-signed** APK was installed on a
clean app data set. All six test wallets were restored from seed phrases, with
the same addresses and balances:

| Wallet | Address | Balance (COCO) |
|---|---|---:|
| `Wallet 4041` | `5GcK67wByDECpQND6DfB6LyXNmQ3fakJQsRKLw8SLfLFMoYb` | 11.357377642808 |
| `Stress Restored` | `5FndypEQRjJsoNbH1qzcZvHKLxcLVyLaJBhVAEQ6AELCsaSU` | 2.898593957102 |
| `Final Restored` | `5FhNPTcVgcLtULJesgPLTmW3x7dgvcUNve8VU3p5GomQdhjQ` | 0.089783685708 |
| `Wallet 8862` | `5FSYWCj2h1BjC3R3LX2qHsS8EM3mwGnMEsV1zbTsXLnRtLja` | 0.499891842854 |
| `Live Account Test` | `5DFJF7tY4bpbpcKPJcBTQaKuCDEPCpiz8TRjpmLeTtweqmXL` | 1.899783685684 |
| `Whole 1` | `5ED9KnY4PMhvDa7Pg41mW3HaLfyN2WgyoUhtQ6vSgC99ELkT` | 0.000891842854 |

A new `Release Fresh` wallet was also created, funded with 0.1 COCO, and spent
from the release build. Release-signed transfers:

| Purpose | Tx hash | Block |
|---|---|---:|
| A → Stress, 0.05 COCO | `0x9895c75b37beb7e7dafdc4594689629d6c7e073d405263ee0e398665231ccfee` | 3021610 |
| Stress → A, 0.05 COCO | `0xee6cb42ebc06b60470079d3d8f1c0cf871f3e278aa2b14bb9bb8631bdbf4d28a` | 3021630 |
| Release Fresh → A, 0.05 COCO | `0x54f574f607ff48fab9d75d587d639d86ef3201331a02a0a3bc416b1876db4d1c` | 3021698 |

Release Fresh funding:

- tx `0xfe56bc5407cda0077fd4b68890546e029f916550752b60b583406ca72a285585`
- balance after funding: `0.100000 COCO`
- after 0.05 send: `0.049891842854 COCO`

After the release-signed install, a further **5 round-trip cycles (10 sends)**
were run on the hardened 204 gateway. Final balances:

- A `11.356836857078` COCO
- `Stress Restored` `2.898053171372` COCO

Final release-signed tx:

- `0x48554e8817a321160cbf95f7682a1d273c3733e94f4aefece968c3c132325ce3`
- block `3022287`
- diagnostics: `Last tx block: 3022287`, `Last error: none`

Diagnostics on the release build:

```text
App: 2.3.0
Server: https://cocoio.cc
Last send: Included: 0xee6cb42…f4d28a @ block 3021630
Last tx: 0xee6cb42ebc06b60470079d3d8f1c0cf871f3e278aa2b14bb9bb8631bdbf4d28a
Last tx block: 3021630
Last error: none
```

## AVAX C-Chain

- Native C-Chain support added.
- Derivation: `m/44'/9000'/0'/0/0`, secp256k1, 0x address.
- Chain ID 43114; decimals 18; RPC `https://api.avax.network/ext/bc/C/rpc`.
- Address for `Wallet 4041`:
  `0x7f5a77da334a761fb380fbdfbe154dc17808f8e5`.
- Independent ethers derivation produced the same address.
- Mainnet balance read: `0.000000 AVAX`.
- Native transfer signing is covered by `EthereumTxTest` with chain ID 43114.
- **Live mainnet/testnet send: pending a funded AVAX source.** No AVAX funds
  were available on the server or test wallets. The app can receive AVAX at the
  address above.

## Solana

- Native SOL support is present with SLIP-0010 path `m/44'/501'/0'/0'/0'`.
- Address for `Wallet 4041`:
  `7yNmT3uf3pdGV9qfHe8LyDAck1pM52FMRT9h55RcYVDA`.
- Independent SLIP-0010 + Ed25519 derivation produced the same address.
- Mainnet balance read: `0.000000 SOL`.
- Solana devnet transaction construction/signing simulation passed; the
  unfunded fee payer correctly returned `InvalidAccountForFee`.
- **Live devnet/mainnet send: pending a funded SOL source/faucet.** The public
  faucet now requires GitHub authentication; no SOL funds were available.

## Release signing and backups

- New release keystore: RSA 4096, alias `coco-wallet`, 10,000-day validity.
- Local vault: `~/.coco-keys/` mode 700; keystore/passwords mode 600.
- Encrypted backup created and restore-tested byte-for-byte.
- **No secrets were added to Git.**
- The release APK is signed with the new key. Debug and release signing are
  different identities, so upgrading from a debug build requires uninstall and
  seed/account restore.

## Regression tests

- `AmountsTest`: exact whole-number and fractional formatting.
- `EthereumTxTest`: EIP-155 native transfer plus AVAX chain ID 43114.
- `StandardDerivationTest`: COCO, BTC, ETH, SOL, AVAX, USDC/USDT vectors.
- `SolanaTxTest`: message/signature construction.
- `LiveMultiChainTest` with `MULTICHAIN_LIVE_TEST=1`: AVAX read-only, SOL
  devnet simulation, ETH/BTC/SOL read-only.
- Default suite: **40 tests, 0 failures, 11 opt-in live tests skipped.**

## Residual items

- Fund `0x7f5a77da334a761fb380fbdfbe154dc17808f8e5` (AVAX C-Chain) and
  `7yNmT3uf3pdGV9qfHe8LyDAck1pM52FMRT9h55RcYVDA` (SOL) with small test
  amounts to complete live send tests.
- EIP-1559 for EVM chains is not implemented; AVAX/ETH use legacy `gasPrice`.
- BTC/ETH mainnet sends remain untested.
- The 204 mainnet node was hardened after this wallet test: RPC is now bound to
  `127.0.0.1` with safe methods.

## APK

- Release: `ANDROID/coco-wallet-2.3.0-release.apk`
- Debug: `ANDROID/coco-wallet-2.3.0-debug.apk`
- Checksums: `ANDROID/SHA256SUMS`
