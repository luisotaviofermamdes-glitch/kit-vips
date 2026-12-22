package br.gojo;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.*;
import java.util.*;

public class VipKits extends JavaPlugin implements Listener {
 private final String[] ids={"ouro","dima","esmeralda","netherite","picareta"};
 private final Material[] icons={Material.GOLD_INGOT,Material.DIAMOND,Material.EMERALD,Material.NETHERITE_INGOT,Material.NETHERITE_PICKAXE};
 private File file; private YamlConfiguration data;
 private static class Menu implements InventoryHolder {
  Inventory inv; public Inventory getInventory(){return inv;}
 }
 public void onEnable(){getDataFolder().mkdirs();file=new File(getDataFolder(),"claims.yml");data=YamlConfiguration.loadConfiguration(file);getServer().getPluginManager().registerEvents(this,this);}
 public boolean onCommand(CommandSender sender,Command cmd,String label,String[] args){
  if(!(sender instanceof Player p)){sender.sendMessage("Apenas jogadores.");return true;}
  if(cmd.getName().equals("kitvip")&&args.length==1){int i=Arrays.asList(ids).indexOf(args[0].toLowerCase(Locale.ROOT));if(i<0)p.sendMessage("Kit invalido.");else claim(p,i);return true;}
  Menu m=new Menu();m.inv=Bukkit.createInventory(m,27,"Kits VIP");
  for(int i=0;i<ids.length;i++){ItemStack s=new ItemStack(icons[i]);ItemMeta meta=s.getItemMeta();meta.setDisplayName("§6VIP "+ids[i].toUpperCase(Locale.ROOT));meta.setLore(List.of(p.hasPermission("gojovipkits."+ids[i])?"§aClique para resgatar":"§cSem permissao","§724 horas de espera"));s.setItemMeta(meta);m.inv.setItem(10+i*2,s);}p.openInventory(m.inv);return true;
 }
 @EventHandler public void click(InventoryClickEvent e){if(!(e.getView().getTopInventory().getHolder() instanceof Menu))return;e.setCancelled(true);int slot=e.getRawSlot();if(slot>=10&&slot<=18&&slot%2==0&&e.getWhoClicked() instanceof Player p){p.closeInventory();claim(p,(slot-10)/2);}}
 @EventHandler public void drag(InventoryDragEvent e){if(e.getView().getTopInventory().getHolder() instanceof Menu)e.setCancelled(true);}
 private ItemStack item(String name,Enchantment enchant,int level){ItemStack s=new ItemStack(Material.valueOf(name));s.addUnsafeEnchantment(enchant,level);return s;}
 private void claim(Player p,int i){
  if(!p.hasPermission("gojovipkits."+ids[i])){p.sendMessage("§cVoce nao possui este VIP.");return;}
  String key=p.getUniqueId()+"."+ids[i];long now=System.currentTimeMillis(),old=data.getLong(key);
  long left=86400000L-(now-old);if(left>0){p.sendMessage("§cAguarde "+((left+59999)/60000)+" minutos.");return;}
  List<ItemStack> items=new ArrayList<>();
  if(i==4){ItemStack special=item("NETHERITE_PICKAXE",Enchantment.EFFICIENCY,7);special.addUnsafeEnchantment(Enchantment.FORTUNE,5);special.addUnsafeEnchantment(Enchantment.UNBREAKING,5);special.addEnchantment(Enchantment.MENDING,1);items.add(special);}else{
  String tier=i==0?"GOLDEN":i==3?"NETHERITE":"DIAMOND";
  for(String part:List.of("HELMET","CHESTPLATE","LEGGINGS","BOOTS"))items.add(item(tier+"_"+part,Enchantment.PROTECTION,new int[]{4,4,5,6}[i]));
  items.add(item(tier+"_SWORD",Enchantment.SHARPNESS,new int[]{3,5,6,7}[i]));
  ItemStack pick=item(tier+"_PICKAXE",Enchantment.EFFICIENCY,new int[]{3,5,6,7}[i]);if(i==3)pick.addUnsafeEnchantment(Enchantment.FORTUNE,5);items.add(pick);
  items.add(new ItemStack(Material.GOLDEN_APPLE,new int[]{16,32,32,64}[i]));items.add(new ItemStack(Material.COOKED_BEEF,64));
  if(i>=2){for(int j=0;j<(i==2?2:4);j++)items.add(new ItemStack(Material.TOTEM_OF_UNDYING));items.add(new ItemStack(Material.ENCHANTED_GOLDEN_APPLE,i==2?4:16));}
  if(i==2)items.add(new ItemStack(Material.EMERALD,64));
  }
  int free=0;for(ItemStack s:p.getInventory().getStorageContents())if(s==null||s.getType().isAir())free++;
  if(free<items.size()){p.sendMessage("§cLibere espaco no inventario.");return;}
  data.set(key,now);try{data.save(file);}catch(IOException ex){data.set(key,old);getLogger().warning(ex.toString());p.sendMessage("§cErro ao salvar. Tente novamente.");return;}
  p.getInventory().addItem(items.toArray(new ItemStack[0]));p.sendMessage("§aKit resgatado!");
 }
}
