package com.progolf.app.commercial;

import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.progolf.sim.economy.CommercialSector;
import com.progolf.sim.equipment.*;
import com.progolf.sim.core.SplitMix64Rng;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class CommercialResourcesTest {
    private static final String SOURCE_HASH = "ab2e45f3ceccd2c53663a8be3437942684511ca5c5d79e3e16bf16f4c314e3da";
    private byte[] source() throws Exception {
        try (var in = getClass().getResourceAsStream("/commercial/catalogue.json")) { return in.readAllBytes(); }
    }
    private String hash(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    @Test void exactApprovedMetadataAndImmutableLookup() throws Exception {
        assertThat(hash(source())).isEqualTo(SOURCE_HASH);
        var resources = CommercialResources.bundled();
        var tree = new ObjectMapper().readTree(source());
        assertThat(resources.brands()).hasSize(34);
        for (var b : tree.path("brands")) {
            var actual = resources.find(b.path("id").asText()).orElseThrow();
            assertThat(actual.name()).isEqualTo(b.path("name").asText());
            assertThat(actual.origin()).isEqualTo(b.path("origin").asText());
            assertThat(actual.sector().id()).isEqualTo(b.path("sector").asText());
            assertThat(actual.tier()).isEqualTo(b.path("tier").asInt());
            assertThat(actual.commercialIdentity()).isEqualTo(b.path("commercial_identity").asText());
        }
        int[] counts = {5,4,4,4,3,4,3,4,3};
        for (var s : CommercialSector.values()) assertThat(resources.brands().values().stream()
                .filter(b -> b.sector() == s).count()).isEqualTo(counts[s.ordinal()]);
        int[] tiers = {6,10,12,6};
        for (int t = 1; t <= 4; t++) {
            int tier = t;
            assertThat(resources.brands().values().stream().filter(b -> b.tier() == tier).count()).isEqualTo(tiers[t-1]);
        }
        assertThat(resources.find(null)).isEmpty();
        assertThat(resources.find("unknown")).isEmpty();
        assertThatThrownBy(() -> resources.brands().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
    @Test void rejectsDuplicateSectorTierDimensionsAndUnsafePaths() throws Exception {
        for (String field : List.of("id", "sector", "tier", "path", "width")) {
            var root = new ObjectMapper().readTree(source());
            var brand = (com.fasterxml.jackson.databind.node.ObjectNode) root.path("brands").get(1);
            switch (field) {
                case "id" -> brand.put("id", "GE01");
                case "sector" -> brand.put("sector", "invented");
                case "tier" -> brand.put("tier", 5);
                case "path" -> ((com.fasterxml.jackson.databind.node.ObjectNode) brand.path("assets").path("primary")).put("path", "assets/../bad.png");
                case "width" -> ((com.fasterxml.jackson.databind.node.ObjectNode) brand.path("assets").path("primary")).put("width", 0);
            }
            assertThatThrownBy(() -> new CommercialResources(root)).as(field).isInstanceOf(IllegalArgumentException.class);
        }
    }
    @Test void all102OriginalsDecodeWithCorrectDimensionsAndTransparency() throws Exception {
        var assetsRoot = Path.of("../frontend/public/commercial-brands").toAbsolutePath().normalize();
        int count = 0;
        for (var brand : CommercialResources.bundled().brands().values()) for (var asset : brand.assets().values()) {
            var path = assetsRoot.resolve(asset.path()).normalize();
            assertThat(path.startsWith(assetsRoot)).isTrue();
            assertThat(hash(Files.readAllBytes(path))).as(asset.path()).isEqualTo(asset.sha256());
            var image = ImageIO.read(path.toFile());
            assertThat(image).as(asset.path()).isNotNull();
            assertThat(image.getWidth()).isEqualTo(asset.width());
            assertThat(image.getHeight()).isEqualTo(asset.height());
            assertThat(image.getColorModel().hasAlpha()).isTrue();
            int min = 255, max = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                var row = image.getRGB(0, y, image.getWidth(), 1, null, 0, image.getWidth());
                for (int pixel : row) { int alpha = pixel >>> 24; min = Math.min(min, alpha); max = Math.max(max, alpha); }
            }
            assertThat(min).as("transparent pixels: " + asset.path()).isZero();
            assertThat(max).as("visible artwork: " + asset.path()).isEqualTo(255);
            image.flush(); count++;
        }
        assertThat(count).isEqualTo(102);
    }
    @Test void independentSponsorAssociationPreservesGearOwnershipLoadoutMoneyAndRng() {
        // Isolated fixture only: sponsor identity is beside, never substituted for, mechanical brand.
        record EndorsementIdentity(String commercialId, EquipmentDeal mechanicalDeal) {}
        var deal = new EquipmentDeal(EquipmentBrand.APEX, 500, 1000, 1, 2, 0.7);
        var inventory = new EquipmentInventory();
        for (var item : EquipmentCatalogue.dealBag(deal.brand(), deal.gearTier(), 1))
            inventory.add(item, 1, EquipmentAcquisition.Method.SPONSORSHIP);
        var before = inventory.snapshot();
        var loadout = new TournamentLoadout(inventory.all().stream().collect(java.util.stream.Collectors.toMap(EquipmentItem::category, i -> i)));
        var account = new com.progolf.sim.economy.FinancialAccount("fixture", java.time.LocalDate.of(2026,1,1));
        var money = account.snapshot();
        var actual = new SplitMix64Rng(42); var control = new SplitMix64Rng(42);
        for (int i = 1; i <= 5; i++) {
            var id = "GE0" + i;
            var association = new EndorsementIdentity(CommercialResources.bundled().find(id).orElseThrow().id(), deal);
            assertThat(association.mechanicalDeal()).isEqualTo(deal);
            assertThat(EquipmentCatalogue.generateUpgrade(EquipmentCategory.DRIVER, actual))
                    .isEqualTo(EquipmentCatalogue.generateUpgrade(EquipmentCategory.DRIVER, control));
            assertThat(inventory.snapshot()).isEqualTo(before);
            assertThat(loadout.selection().values()).containsExactlyInAnyOrderElementsOf(before.owned());
            assertThat(account.snapshot()).isEqualTo(money);
        }
        assertThat(actual.nextLong()).isEqualTo(control.nextLong());
    }
}
