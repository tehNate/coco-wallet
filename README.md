# CoCo Wallet

Standalone Android wallet for the CoCo / Company Coin ecosystem.

- **Package:** `com.companycoin.wallet`
- **Version:** 2.3.0 (versionCode 10)
- **Min SDK:** 24
- **Target SDK:** 34
- **License:** GNU General Public License v3.0
- **Release APK:** `ANDROID/coco-wallet-2.3.0-release.apk`
- **Debug APK:** `ANDROID/coco-wallet-2.3.0-debug.apk`

## Supported functionality

| Asset | Balance / receive address | Send |
|---|---|---|
| **CoCo (COCO)** | Yes | Yes — server-assisted, signed on-device |
| Bitcoin (BTC) | Yes | Implemented — mainnet testing pending |
| Ethereum (ETH) | Yes | Implemented — mainnet testing pending |
| **Avalanche (AVAX C-Chain)** | Yes | Native, signed on-device — live send pending funding |
| **Solana (SOL)** | Yes | Native, signed on-device — live send pending funding |
| USDC / USDT (ERC-20) | Yes | Implemented — mainnet testing pending |

CoCo signing happens on-device; the CoCo website API prepares and submits the
transfer. BTC uses mempool.space for UTXOs, fees, and broadcast. ETH/ERC-20 and
AVAX use the configured JSON-RPC endpoint. SOL uses the configured Solana RPC.
AVAX and SOL keys stay on the device; no server-side signing.

## Mainnet status (2026-12-02)

CoCo mainnet create / load / fund / send / receive was tested on **2.2.0** with
**25 successful transfers**, including **11 complete round-trip cycles**
(22 sends). The **2.3.0 release-signed** build was then installed on clean app
data and all six wallets were restored from seed; a full release-signed
round-trip succeeded (tx `0x9895c75b…` → `0xee6cb42e…`).

AVAX C-Chain and SOL support are present with on-device signing, verified
address derivation and read-only mainnet balances. Live AVAX/SOL sends are
pending a funded test amount; the receiving addresses are in the release report.

See [`docs/RELEASE_2.3.0.md`](docs/RELEASE_2.3.0.md) and
[`docs/MAINNET_TEST.md`](docs/MAINNET_TEST.md).

### 2.3.0 additions

- **Native AVAX C-Chain**: secp256k1, `m/44'/9000'/0'/0/0`, chain ID 43114,
  receive/balance/send UI and on-device signing.
- **Native SOL**: `m/44'/501'/0'/0'/0'`, on-device Ed25519 signing.
- **Production release signing**: RSA 4096 `coco-wallet` key, encrypted
  local backup, release APK.
- **Release-signed install test**: uninstall debug, install release, restore
  all wallets from seed, send/receive on mainnet.

### 2.2.0 fixes

- **Exact COCO balance formatting.** Whole-number balances (for example 1 or 3
  COCO) now display as `1.000000` / `3.000000`, not `0.000000`. Amount parsing
  and formatting now use `BigDecimal` in
  `shared/wallet-core/src/main/java/com/companycoin/wallet/crypto/Amounts.kt`.
- **Transaction hash receipts.** Send success now shows the **extrinsic hash**
  and inclusion block, not the block hash. Diagnostics additionally records
  `Last tx` and `Last tx block`.
- **Balance/fee preflight.** COCO sends are checked against the spendable
  balance plus a 0.001 COCO fee reserve before signing. An unaffordable send is
  rejected locally; no fee is paid and no nonce is consumed.
- **Duplicate import cleanup.** Importing the same mnemonic or raw seed now
  switches to the existing wallet instead of creating another entry. Existing
  duplicate entries are removed on first launch.
- **Version and diagnostics.** Diagnostics now show the exact server, address,
  formatted balance, last send, last tx hash, and last tx block.

### 2.1.2 baseline

- Planck conversion fix for COCO balances.
- Standard BIP39/BIP32 derivation for BTC/ETH/USDC/USDT and standard
  BIP39/SLIP-0010 derivation for SOL.
- BTC/ETH/SOL transfer implementations and ERC-20 transfers.

## Derivation

- **CoCo:** Substrate `mnemonicToMiniSecret` + Ed25519, SS58 prefix 42.
- **BTC/ETH/USDC/USDT:** standard BIP39 seed + BIP32:
  - BTC `m/44'/0'/0'/0/0`
  - ETH `m/44'/60'/0'/0/0`
- **SOL:** standard BIP39 + SLIP-0010:
  - `m/44'/501'/0'/0'/0'`

The BTC/ETH/SOL addresses match MetaMask, Electrum, and Phantom for the same
mnemonic. Wallets created by test builds <= 2.0.2 are re-derived on first launch;
the old non-standard keys are preserved under `legacy_*` preferences.

## Build

Requirements: JDK 17 and Android SDK 34.

```bash
cd wallet-app
./gradlew assembleDebug
```

The output APK is written under `wallet-app/app/build/outputs/apk/debug/`.

Release signing uses a local production keystore. Set `COCO_STORE_FILE`,
`COCO_STORE_PASSWORD`, `COCO_KEY_ALIAS`, and `COCO_KEY_PASSWORD` in the build
environment; never commit the keystore or passwords.

```bash
cd wallet-app
set -a; . ~/.coco-keys/secrets.env; set +a
./gradlew assembleRelease
```
The release APK is written under `wallet-app/app/build/outputs/apk/release/`.

## Tests

```bash
cd wallet-app
./gradlew :wallet-core:test
```

The offline suite covers CoCo/Ed25519, exact amount conversion, standard
BIP39/BIP32/SLIP-0010 vectors, ETH address/signing, BTC P2PKH transaction
signing (verified with bitcoinj), and Solana message/signature construction.
The 2.3.0 run completed **40 tests, 0 failures, 11 opt-in live tests skipped**
(plus AVAX/SOL multichain live checks with `MULTICHAIN_LIVE_TEST=1`).

Real CoCo mainnet create/load/fund/send/receive tests are documented in
[`docs/MAINNET_TEST.md`](docs/MAINNET_TEST.md). Release-signing, AVAX, and SOL
details are in [`docs/RELEASE_2.3.0.md`](docs/RELEASE_2.3.0.md).

Opt-in live checks:

```bash
# Read-only Sepolia / BTC testnet / Solana devnet + Solana devnet simulation
MULTICHAIN_LIVE_TEST=1 ./gradlew :wallet-core:testDebugUnitTest \
  --tests 'com.companycoin.wallet.crypto.LiveMultiChainTest'

# Real Solana devnet send; fund the key at https://faucet.solana.com first
SOLANA_LIVE_TEST=1 SOLANA_TEST_PRIVATE_KEY=<64-hex> ./gradlew :wallet-core:testDebugUnitTest \
  --tests 'com.companycoin.wallet.crypto.LiveMultiChainTest'
```

## Known limitations

- The release APK is signed with the project release key; the project has not
  been independently audited. Debug builds use a separate debug key.
- AVAX/SOL live sends are implemented and unit/derivation tested, but need a
  funded test amount before we can claim a live mainnet transfer. BTC/ETH
  sends remain untested on mainnet.
- AVAX/ETH use legacy `gasPrice`; EIP-1559 is not implemented.
- BTC sends from legacy P2PKH inputs. No RBF/CPFP, and the fee estimate is
  conservative rather than exact.
- ERC-20 sends use a fixed gas limit.
- Solana uses the standard 5,000-lamport fee; no priority fee.
- Transaction history is not shown in the UI.
- The testnet toggle uses the same seed material. Do not reuse a mainnet seed for
  testnet, and do not send real funds to testnet addresses.

## License

GPL-3.0. See `LICENSE`.
