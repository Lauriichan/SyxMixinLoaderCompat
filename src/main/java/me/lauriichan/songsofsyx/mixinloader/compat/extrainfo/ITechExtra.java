package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo;

import init.tech.CostBenefit;
import view.ui.tech.Node_Extra;

/**
 * Duck interface implemented by {@code TechMixin} on {@code init.tech.TECH} to expose
 * Extra Info's extra tech metadata without adding public methods directly via Mixin.
 */
public interface ITechExtra {

    CostBenefit extraInfo$getCostBenefit();

    Node_Extra extraInfo$getExtra();
}
